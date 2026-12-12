package com.restaurant.system.mapper;

import com.restaurant.system.dto.request.MenuItemRequest;
import com.restaurant.system.dto.response.MenuItemImageResponse;
import com.restaurant.system.dto.response.MenuItemResponse;
import com.restaurant.system.entity.CategoryEntity;
import com.restaurant.system.entity.MenuItemEntity;
import com.restaurant.system.entity.MenuItemImageEntity;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Component
public class MenuItemMapper {

    // ---------- Menu item ----------

    // Request -> Entity (images are attached in the service after upload)
    public MenuItemEntity toEntity(MenuItemRequest request, CategoryEntity category) {
        return MenuItemEntity.builder()
                .category(category)
                .name(request.getName().trim())
                .description(request.getDescription())
                .price(request.getPrice())
                .isAvailable(resolveAvailable(request))
                .build();
    }

    // Request -> existing Entity (update)
    public void updateEntity(MenuItemRequest request, CategoryEntity category, MenuItemEntity entity) {
        entity.setCategory(category);
        entity.setName(request.getName().trim());
        entity.setDescription(request.getDescription());
        entity.setPrice(request.getPrice());
        entity.setIsAvailable(resolveAvailable(request));
    }

    // Entity -> Response
    public MenuItemResponse toMenuResponse(MenuItemEntity menuItem) {
        if (menuItem == null) {
            return null;
        }
        return new MenuItemResponse(
                menuItem.getId(),
                menuItem.getCategory().getId(),
                menuItem.getCategory().getName(),
                menuItem.getName(),
                menuItem.getDescription(),
                getPrimaryImageUrl(menuItem.getImages()),
                menuItem.getPrice(),
                menuItem.getIsAvailable(),
                menuItem.getCreatedAt(),
                menuItem.getUpdatedAt(),
                toImageResponseList(menuItem.getImages()));
    }

    public List<MenuItemResponse> toMenuResponseList(List<MenuItemEntity> menuItems) {
        return menuItems.stream()
                .map(this::toMenuResponse)
                .toList();
    }

    // ---------- Image ----------

    public MenuItemImageResponse toImageResponse(MenuItemImageEntity image) {
        if (image == null) {
            return null;
        }
        return new MenuItemImageResponse(
                image.getId(),
                image.getImageUrl(),
                image.isPrimaryImage(),
                image.getDisplayOrder()
        );
    }

    public List<MenuItemImageResponse> toImageResponseList(List<MenuItemImageEntity> images) {
        if (images == null) {
            return Collections.emptyList();
        }
        return images.stream()
                .sorted(Comparator.comparingInt(MenuItemImageEntity::getDisplayOrder))
                .map(this::toImageResponse)
                .toList();
    }

    // Primary image URL, or the first image if none is marked primary
    private String getPrimaryImageUrl(List<MenuItemImageEntity> images) {
        if (images == null || images.isEmpty()) {
            return null;
        }
        return images.stream()
                .filter(MenuItemImageEntity::isPrimaryImage)
                .findFirst()
                .orElseGet(() -> images.stream()
                        .min(Comparator.comparingInt(MenuItemImageEntity::getDisplayOrder))
                        .orElse(images.get(0)))
                .getImageUrl();
    }

    private boolean resolveAvailable(MenuItemRequest request) {
        return request.getIsAvailable() == null || request.getIsAvailable();
    }
}