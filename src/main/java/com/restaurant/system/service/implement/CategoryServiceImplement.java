package com.restaurant.system.service.implement;

import com.restaurant.system.dto.request.CategoryRequest;
import com.restaurant.system.dto.response.CategoryResponse;
import com.restaurant.system.entity.CategoryEntity;
import com.restaurant.system.exception.BadRequestException;
import com.restaurant.system.mapper.CategoryMapper;
import com.restaurant.system.repository.CategoryRepository;
import com.restaurant.system.repository.MenuItemRepository;
import com.restaurant.system.service.CategoryService;
import com.restaurant.system.service.ImageStorageService;
import com.restaurant.system.service.ImageStorageService.UploadedImage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImplement implements CategoryService {

    private static final String FOLDER = "restaurant/categories";
    private static final long MAX_ICON_SIZE = 2L * 1024 * 1024; // 2 MB

    private final CategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final ImageStorageService imageStorage;
    private final CategoryMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> categories(boolean includeInactive) {
        List<CategoryEntity> list = includeInactive
                ? categoryRepository.findAllByOrderBySortOrderAscIdAsc()
                : categoryRepository.findByIsActiveTrueOrderBySortOrderAscIdAsc();
        return mapper.toResponseList(list);
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategory(Long id) {
        return mapper.toResponse(findCategory(id));
    }

    @Override
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request, MultipartFile icon) {
        String name = request.getName().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new BadRequestException("Category already exists: " + name);
        }
        validateIcon(icon);

        CategoryEntity category = mapper.toEntity(request);

        UploadedImage uploaded = null;
        try {
            if (hasFile(icon)) {
                uploaded = imageStorage.upload(icon, FOLDER);
                category.setIconUrl(uploaded.url());
                category.setPublicId(uploaded.publicId());
            }
            return mapper.toResponse(categoryRepository.save(category));
        } catch (RuntimeException e) {
            if (uploaded != null) imageStorage.delete(uploaded.publicId()); // no orphan file
            throw e;
        }
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request, MultipartFile icon) {
        CategoryEntity category = findCategory(id);
        String name = request.getName().trim();
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new BadRequestException("Category already exists: " + name);
        }
        validateIcon(icon);

        mapper.updateEntity(request, category);

        String oldPublicId = category.getPublicId();
        UploadedImage uploaded = null;
        try {
            if (hasFile(icon)) {
                uploaded = imageStorage.upload(icon, FOLDER);
                category.setIconUrl(uploaded.url());
                category.setPublicId(uploaded.publicId());
            }
            CategoryEntity saved = categoryRepository.save(category);
            if (uploaded != null && oldPublicId != null) {
                imageStorage.delete(oldPublicId); // remove the replaced icon
            }
            return mapper.toResponse(saved);
        } catch (RuntimeException e) {
            if (uploaded != null) imageStorage.delete(uploaded.publicId());
            throw e;
        }
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        CategoryEntity category = findCategory(id);
        if (menuItemRepository.existsByCategoryId(id)) {
            throw new BadRequestException(
                    "Cannot delete a category that still has menu items. Deactivate it instead.");
        }
        String publicId = category.getPublicId();
        categoryRepository.delete(category);
        if (publicId != null) {
            imageStorage.delete(publicId);
        }
    }

    // ---------- helpers ----------

    private CategoryEntity findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Category not found: " + id));
    }

    private boolean hasFile(MultipartFile f) {
        return f != null && !f.isEmpty();
    }

    private void validateIcon(MultipartFile icon) {
        if (!hasFile(icon)) return;
        String type = icon.getContentType();
        if (type == null || !type.startsWith("image/")) {
            throw new BadRequestException("Icon must be an image file");
        }
        if (icon.getSize() > MAX_ICON_SIZE) {
            throw new BadRequestException("Icon too large (max 2 MB)");
        }
    }
}