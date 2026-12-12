package com.restaurant.system.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record MenuItemResponse(Long id, Long categoryId, String categoryName, String name,
                               String description, String imageUrl, BigDecimal price,
                               Boolean isAvailable, LocalDateTime createdAt,
                               LocalDateTime updatedAt, List<MenuItemImageResponse> images) {
}