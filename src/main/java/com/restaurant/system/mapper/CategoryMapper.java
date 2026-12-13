package com.restaurant.system.mapper;

import com.restaurant.system.dto.request.CategoryRequest;
import com.restaurant.system.dto.response.CategoryResponse;
import com.restaurant.system.entity.CategoryEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CategoryMapper {

    public CategoryEntity toEntity(CategoryRequest request) {
        return CategoryEntity.builder()
                .name(request.getName().trim())
                .sortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder())
                .isActive(request.getIsActive() == null || request.getIsActive())
                .build();
    }

    public void updateEntity(CategoryRequest request, CategoryEntity entity) {
        entity.setName(request.getName().trim());
        if (request.getSortOrder() != null) {
            entity.setSortOrder(request.getSortOrder());
        }
        if (request.getIsActive() != null) {
            entity.setIsActive(request.getIsActive());
        }
    }

    public CategoryResponse toResponse(CategoryEntity c) {
        if (c == null) return null;
        return new CategoryResponse(c.getId(), c.getName(), c.getIconUrl(),
                c.getSortOrder(), c.getIsActive());
    }

    public List<CategoryResponse> toResponseList(List<CategoryEntity> list) {
        return list.stream().map(this::toResponse).toList();
    }
}