package com.restaurant.system.dto.response;

public record CategoryResponse(
        Long id,
        String name,
        String iconUrl,
        Integer sortOrder,
        Boolean isActive
) {}