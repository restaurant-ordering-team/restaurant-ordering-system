package com.restaurant.system.dto.response;

public record MenuItemImageResponse(
        Long id,
        String imageUrl,
        boolean primary,
        int displayOrder
) {}