package com.restaurant.system.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MenuItemResponse(Long id, Long categoryId, String categoryName, String name,
                               String description, BigDecimal price, Boolean isAvailable,
                               LocalDateTime createdAt, LocalDateTime updatedAt) {
}
