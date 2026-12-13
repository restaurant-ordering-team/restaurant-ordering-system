package com.restaurant.system.service;

import com.restaurant.system.dto.request.CategoryRequest;
import com.restaurant.system.dto.response.CategoryResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface CategoryService {

    List<CategoryResponse> categories(boolean includeInactive);

    CategoryResponse getCategory(Long id);

    CategoryResponse createCategory(CategoryRequest request, MultipartFile icon);

    CategoryResponse updateCategory(Long id, CategoryRequest request, MultipartFile icon);

    void deleteCategory(Long id);
}