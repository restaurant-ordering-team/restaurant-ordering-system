package com.restaurant.system.controller;

import com.restaurant.system.dto.request.CategoryRequest;
import com.restaurant.system.dto.response.ApiResponse;
import com.restaurant.system.dto.response.CategoryResponse;
import com.restaurant.system.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Category", description = "Menu category management")
public class CategoryController {

    private final CategoryService categoryService;

    // ---------- public ----------

    @GetMapping
    @Operation(summary = "List active categories (public)")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> list() {
        return ResponseEntity.ok(ApiResponse.success(
                "Categories retrieved successfully", categoryService.categories(false)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one category")
    public ResponseEntity<ApiResponse<CategoryResponse>> get(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Category retrieved successfully", categoryService.getCategory(id)));
    }

    // ---------- admin ----------

    @GetMapping("/manage")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all categories including inactive (admin only)")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> listAll() {
        return ResponseEntity.ok(ApiResponse.success(
                "All categories retrieved successfully", categoryService.categories(true)));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a category with optional icon (admin only)")
    public ResponseEntity<ApiResponse<CategoryResponse>> create(
            @Valid @ModelAttribute CategoryRequest request,
            @RequestPart(value = "icon", required = false) MultipartFile icon) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                "Category created successfully", categoryService.createCategory(request, icon)));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a category, optionally replacing its icon (admin only)")
    public ResponseEntity<ApiResponse<CategoryResponse>> update(
            @PathVariable Long id,
            @Valid @ModelAttribute CategoryRequest request,
            @RequestPart(value = "icon", required = false) MultipartFile icon) {
        return ResponseEntity.ok(ApiResponse.success(
                "Category updated successfully", categoryService.updateCategory(id, request, icon)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a category (admin only)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Category deleted successfully", null));
    }
}