package com.restaurant.system.controller;

import com.restaurant.system.dto.request.MenuItemRequest;
import com.restaurant.system.dto.response.ApiResponse;
import com.restaurant.system.dto.response.MenuItemResponse;
import com.restaurant.system.service.CatalogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu-items")
@RequiredArgsConstructor
public class MenuItemController {
    private final CatalogService catalogService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','WAITER','CASHIER','KITCHEN_STAFF','PUBLIC_USER')")
    public ResponseEntity<ApiResponse<List<MenuItemResponse>>> list(
            @RequestParam(required = false) Long categoryId) {
        return ResponseEntity.ok(ApiResponse.success("Menu items retrieved", catalogService.menuItems(categoryId, false)));
    }

    @GetMapping("/manage")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<MenuItemResponse>>> listAll(
            @RequestParam(required = false) Long categoryId) {
        return ResponseEntity.ok(ApiResponse.success("Menu items retrieved", catalogService.menuItems(categoryId, true)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','WAITER','CASHIER','KITCHEN_STAFF','PUBLIC_USER')")
    public ResponseEntity<ApiResponse<MenuItemResponse>> get(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Menu item retrieved", catalogService.getMenuItem(id, false)));
    }

    @GetMapping("/manage/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MenuItemResponse>> getForManagement(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Menu item retrieved", catalogService.getMenuItem(id, true)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MenuItemResponse>> create(@Valid @RequestBody MenuItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Menu item created", catalogService.createMenuItem(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MenuItemResponse>> update(@PathVariable Long id,
            @Valid @RequestBody MenuItemRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Menu item updated", catalogService.updateMenuItem(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        catalogService.deleteMenuItem(id);
        return ResponseEntity.ok(ApiResponse.success("Menu item marked unavailable", null));
    }
}
