package com.restaurant.system.service.implement;

import com.restaurant.system.dto.request.MenuItemRequest;
import com.restaurant.system.dto.response.MenuItemResponse;
import com.restaurant.system.entity.CategoryEntity;
import com.restaurant.system.entity.MenuItemEntity;
import com.restaurant.system.entity.MenuItemImageEntity;
import com.restaurant.system.exception.BadRequestException;
import com.restaurant.system.mapper.MenuItemMapper;
import com.restaurant.system.repository.CategoryRepository;
import com.restaurant.system.repository.MenuItemImageRepository;
import com.restaurant.system.repository.MenuItemRepository;
import com.restaurant.system.service.AuditLogService;
import com.restaurant.system.service.ImageStorageService;
import com.restaurant.system.service.MenuItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MenuItemServiceImplement implements MenuItemService {
    private static final String IMAGE_FOLDER = "restaurant/menu-items";
    private static final int MAX_IMAGES = 5;
    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024; // 5 MB

    private final MenuItemRepository  menuItemRepository;
    private final MenuItemMapper menuItemMapper;
    private final CategoryRepository  categoryRepository;
    private final ImageStorageService imageStorageService;


    @Override
    public List<MenuItemResponse> menuItems(Long categoryId, boolean includeUnavailable) {
        List<MenuItemEntity> items;
        if (categoryId == null) {
            items = includeUnavailable ? menuItemRepository.findAll()
                    : menuItemRepository.findByIsAvailableTrue();
        } else{
            items = includeUnavailable? menuItemRepository.findByCategoryId(categoryId):
                    menuItemRepository.findByCategoryIdAndIsAvailableTrue(categoryId);
        }
        return menuItemMapper.toMenuResponseList(items);
    }

    @Override
    public MenuItemResponse getMenuItem(Long id, boolean includeUnavailable) {
        MenuItemEntity item = includeUnavailable ? findItem(id) :
                menuItemRepository.findByIdAndIsAvailableTrue(id).orElseThrow(
                        () -> new BadRequestException("Item not found")
                );
        return menuItemMapper.toMenuResponse(item);
    }

    @Override
    @Transactional
    public MenuItemResponse createMenuItem(MenuItemRequest request, List<MultipartFile> images) {
        CategoryEntity category = findCategory(request.getCategoryId());
        List<MultipartFile> files = cleanFiles(images);
        validateFiles(files, 0);

        MenuItemEntity item = menuItemMapper.toEntity(request, category);

        List<ImageStorageService.UploadedImage> uploaded = new ArrayList<>();
        try {
            for (MultipartFile file : files) {
                uploaded.add(imageStorageService.upload(file, IMAGE_FOLDER));
            }
            int order = 0;

            for (ImageStorageService.UploadedImage up : uploaded) {
                item.getImages().add(newImage(item, up, order, order == 0));
                order++;
            }
            return menuItemMapper.toMenuResponse(menuItemRepository.save(item));
        } catch (RuntimeException e) {

            uploaded.forEach(u -> imageStorageService.delete(u.publicId())); // no orphan files
            throw e;
        }
    }

    @Override
    @Transactional
    public MenuItemResponse updateMenuItem(Long id, MenuItemRequest request) {
        MenuItemEntity item = findItem(id);
        menuItemMapper.updateEntity(request, findCategory(request.getCategoryId()), item);
        return menuItemMapper.toMenuResponse(menuItemRepository.save(item));
    }

    @Override
    @Transactional
    public void deleteMenuItem(Long id) {
        MenuItemEntity item = findItem(id);
        List<String> publicIds = item.getImages().stream()
                .map(MenuItemImageEntity::getPublicId)
                .toList();
        menuItemRepository.delete(item);
        publicIds.forEach(imageStorageService::delete);
    }

    // ---------- images ----------

    @Override
    @Transactional
    public MenuItemResponse addImages(Long id, List<MultipartFile> images) {
        MenuItemEntity item = findItem(id);
        List<MultipartFile> files = cleanFiles(images);
        if (files.isEmpty()) {
            throw new BadRequestException("No images provided");
        }
        validateFiles(files, item.getImages().size());

        int nextOrder = item.getImages().stream()
                .mapToInt(MenuItemImageEntity::getDisplayOrder)
                .max().orElse(-1) + 1;
        boolean hasPrimary = item.getImages().stream()
                .anyMatch(MenuItemImageEntity::isPrimaryImage);

        List<ImageStorageService.UploadedImage> uploaded = new ArrayList<>();
        try {
            for (MultipartFile file : files) {
                uploaded.add(imageStorageService.upload(file, IMAGE_FOLDER));
            }
            for (ImageStorageService.UploadedImage up : uploaded) {
                item.getImages().add(newImage(item, up, nextOrder++, !hasPrimary));
                hasPrimary = true;
            }
            return menuItemMapper.toMenuResponse(menuItemRepository.save(item));
        } catch (RuntimeException e) {
            uploaded.forEach(u -> imageStorageService.delete(u.publicId()));
            throw e;
        }
    }

    @Override
    @Transactional
    public MenuItemResponse setPrimaryImage(Long id, Long imageId) {
        MenuItemEntity item = findItem(id);
        MenuItemImageEntity target = findImage(item, imageId);
        item.getImages().forEach(i -> i.setPrimaryImage(i == target));
        return menuItemMapper.toMenuResponse(menuItemRepository.save(item));
    }

    @Override
    @Transactional
    public MenuItemResponse deleteImage(Long id, Long imageId) {
        MenuItemEntity item = findItem(id);
        MenuItemImageEntity image = findImage(item, imageId);
        boolean wasPrimary = image.isPrimaryImage();
        String publicId = image.getPublicId();

        item.getImages().remove(image); // orphanRemoval deletes the row

        if (wasPrimary) {
            item.getImages().stream()
                    .min(Comparator.comparingInt(MenuItemImageEntity::getDisplayOrder))
                    .ifPresent(i -> i.setPrimaryImage(true));
        }
        MenuItemEntity saved = menuItemRepository.save(item);
        imageStorageService.delete(publicId);
        return menuItemMapper.toMenuResponse(saved);
    }

    // ---------- helpers ----------

    private MenuItemEntity findItem(Long id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Menu item not found: " + id));
    }

    private CategoryEntity findCategory(Long categoryId) {
        if (categoryId == null) {
            throw new BadRequestException("Category is required");
        }
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new BadRequestException("Category not found: " + categoryId));
    }

    private MenuItemImageEntity findImage(MenuItemEntity item, Long imageId) {
        return item.getImages().stream()
                .filter(i -> i.getId().equals(imageId))
                .findFirst()
                .orElseThrow(() -> new BadRequestException(
                        "Image " + imageId + " does not belong to this menu item"));
    }

    private MenuItemImageEntity newImage(MenuItemEntity item, ImageStorageService.UploadedImage up,
                                         int order, boolean primary) {
        MenuItemImageEntity img = new MenuItemImageEntity();
        img.setMenu(item);
        img.setImageUrl(up.url());
        img.setPublicId(up.publicId());
        img.setDisplayOrder(order);
        img.setPrimaryImage(primary);
        return img;
    }

    private List<MultipartFile> cleanFiles(List<MultipartFile> files) {
        if (files == null) return List.of();
        return files.stream().filter(f -> f != null && !f.isEmpty()).toList();
    }

    private void validateFiles(List<MultipartFile> files, int existingCount) {
        if (existingCount + files.size() > MAX_IMAGES) {
            throw new BadRequestException("A menu item can have at most " + MAX_IMAGES + " images");
        }
        for (MultipartFile f : files) {
            String type = f.getContentType();
            if (type == null || !type.startsWith("image/")) {
                throw new BadRequestException("Only image files are allowed: " + f.getOriginalFilename());
            }
            if (f.getSize() > MAX_FILE_SIZE) {
                throw new BadRequestException("Image too large (max 5 MB): " + f.getOriginalFilename());
            }
        }
    }
}
