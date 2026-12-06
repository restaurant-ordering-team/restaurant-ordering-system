package com.restaurant.system.dto.response;

public record CategoryResponse(Long id, String name, Integer sortOrder, Boolean isActive) {
}
