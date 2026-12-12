package com.restaurant.system.service;

import com.restaurant.system.dto.request.CategoryRequest;
import com.restaurant.system.dto.request.MenuItemRequest;
import com.restaurant.system.dto.response.CategoryResponse;
import com.restaurant.system.dto.response.MenuItemResponse;
import com.restaurant.system.entity.CategoryEntity;
import com.restaurant.system.entity.MenuItemEntity;
import com.restaurant.system.exception.ResourceNotFoundException;
import com.restaurant.system.repository.CategoryRepository;
import com.restaurant.system.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CatalogService {
    private final CategoryRepository categoryRepository;
    private final AuditLogService auditLogService;
    private final MenuItemRepository menuItemRepository;

    @Transactional(readOnly = true)
    public List<CategoryResponse> categories(boolean includeInactive) {
        List<CategoryEntity> categories = includeInactive
                ? categoryRepository.findAll().stream()
                    .sorted(java.util.Comparator.comparing(CategoryEntity::getSortOrder,
                            java.util.Comparator.nullsLast(Integer::compareTo)))
                    .toList()
                : categoryRepository.findByIsActiveTrueOrderBySortOrderAscNameAsc();
        return categories.stream().map(this::toCategoryResponse).toList();
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        String name = request.getName().trim();
        if (categoryRepository.existsByNameIgnoreCase(name))
            throw new IllegalStateException("A category with this name already exists");
        CategoryEntity category = new CategoryEntity();
        apply(category, request, name);
        category = categoryRepository.save(category);
        auditLogService.record("CATEGORY_CREATED", "CATEGORY", category.getId(), "Category created: " + name);
        return toCategoryResponse(category);
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        CategoryEntity category = findCategory(id);
        String name = request.getName().trim();
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id))
            throw new IllegalStateException("A category with this name already exists");
        apply(category, request, name);
        category = categoryRepository.save(category);
        auditLogService.record("CATEGORY_UPDATED", "CATEGORY", id, "Category updated: " + name);
        return toCategoryResponse(category);
    }

    @Transactional
    public void deleteCategory(Long id) {
        CategoryEntity category = findCategory(id);
        if (categoryRepository.existsById(id))
            throw new IllegalStateException("Category has menu items; deactivate it instead of deleting it");
        categoryRepository.delete(category);
        auditLogService.record("CATEGORY_DELETED", "CATEGORY", id, "Category deleted: " + category.getName());
    }

    private void apply(CategoryEntity category, CategoryRequest request, String name) {
        category.setName(name);
        category.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        category.setIsActive(request.getIsActive() == null || request.getIsActive());
    }


    private CategoryEntity findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
    }

    private CategoryResponse toCategoryResponse(CategoryEntity category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getSortOrder(), category.getIsActive());
    }

}
