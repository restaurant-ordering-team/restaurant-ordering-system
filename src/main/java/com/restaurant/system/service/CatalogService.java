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
    private final MenuItemRepository menuItemRepository;
    private final AuditLogService auditLogService;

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
        if (menuItemRepository.existsByCategory_Id(id))
            throw new IllegalStateException("Category has menu items; deactivate it instead of deleting it");
        categoryRepository.delete(category);
        auditLogService.record("CATEGORY_DELETED", "CATEGORY", id, "Category deleted: " + category.getName());
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponse> menuItems(Long categoryId, boolean includeUnavailable) {
        List<MenuItemEntity> items;
        if (categoryId != null) {
            CategoryEntity category = findCategory(categoryId);
            if (!includeUnavailable && !Boolean.TRUE.equals(category.getIsActive())) return List.of();
            items = includeUnavailable ? menuItemRepository.findByCategory_IdOrderByNameAsc(categoryId)
                    : menuItemRepository.findByCategory_IdAndIsAvailableTrueOrderByNameAsc(categoryId);
        } else {
            items = includeUnavailable ? menuItemRepository.findAll()
                    : menuItemRepository.findByIsAvailableTrueOrderByNameAsc();
        }
        return items.stream()
                .filter(item -> includeUnavailable || Boolean.TRUE.equals(item.getCategory().getIsActive()))
                .map(this::toMenuItemResponse).toList();
    }

    @Transactional(readOnly = true)
    public MenuItemResponse getMenuItem(Long id, boolean includeUnavailable) {
        MenuItemEntity item = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found: " + id));
        if (!includeUnavailable && (!Boolean.TRUE.equals(item.getIsAvailable())
                || !Boolean.TRUE.equals(item.getCategory().getIsActive())))
            throw new ResourceNotFoundException("Menu item not found: " + id);
        return toMenuItemResponse(item);
    }

    @Transactional
    public MenuItemResponse createMenuItem(MenuItemRequest request) {
        MenuItemEntity item = new MenuItemEntity();
        apply(item, request);
        item = menuItemRepository.save(item);
        auditLogService.record("MENU_ITEM_CREATED", "MENU_ITEM", item.getId(), "Menu item created: " + item.getName());
        return toMenuItemResponse(item);
    }

    @Transactional
    public MenuItemResponse updateMenuItem(Long id, MenuItemRequest request) {
        MenuItemEntity item = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found: " + id));
        apply(item, request);
        item = menuItemRepository.save(item);
        auditLogService.record("MENU_ITEM_UPDATED", "MENU_ITEM", id, "Menu item updated: " + item.getName());
        return toMenuItemResponse(item);
    }

    @Transactional
    public void deleteMenuItem(Long id) {
        MenuItemEntity item = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found: " + id));
        item.setIsAvailable(false);
        menuItemRepository.save(item);
        auditLogService.record("MENU_ITEM_DISABLED", "MENU_ITEM", id, "Menu item marked unavailable: " + item.getName());
    }

    private void apply(CategoryEntity category, CategoryRequest request, String name) {
        category.setName(name);
        category.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        category.setIsActive(request.getIsActive() == null || request.getIsActive());
    }

    private void apply(MenuItemEntity item, MenuItemRequest request) {
        CategoryEntity category = findCategory(request.getCategoryId());
        if (!Boolean.TRUE.equals(category.getIsActive()))
            throw new IllegalArgumentException("Menu items must belong to an active category");
        item.setCategory(category);
        item.setName(request.getName().trim());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setIsAvailable(request.getIsAvailable() == null || request.getIsAvailable());
    }

    private CategoryEntity findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
    }

    private CategoryResponse toCategoryResponse(CategoryEntity category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getSortOrder(), category.getIsActive());
    }

    private MenuItemResponse toMenuItemResponse(MenuItemEntity item) {
        return new MenuItemResponse(item.getId(), item.getCategory().getId(), item.getCategory().getName(),
                item.getName(), item.getDescription(), item.getPrice(), item.getIsAvailable(),
                item.getCreatedAt(), item.getUpdatedAt());
    }
}
