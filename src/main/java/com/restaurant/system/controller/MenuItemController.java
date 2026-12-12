package com.restaurant.system.Controller;

import com.restaurant.system.dto.request.MenuItemRequest;
import com.restaurant.system.dto.response.ApiResponse;
import com.restaurant.system.dto.response.MenuItemResponse;
import com.restaurant.system.service.MenuItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/menu-items")
@RequiredArgsConstructor
@Tag(name = "Menu", description = "Menu item and image management")
public class MenuItemController {

    private static final Set<String> STAFF_ROLES =
            Set.of("ROLE_ADMIN", "ROLE_WAITER", "ROLE_KITCHEN_STAFF", "ROLE_CASHIER");

    private final MenuItemService menuItemService;

    // ---------- read ----------

    @GetMapping
    @Operation(summary = "List menu items (unavailable items are shown to staff only)")
    public ResponseEntity<ApiResponse<List<MenuItemResponse>>> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "false") boolean includeUnavailable,
            Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                "Menu items retrieved successfully",
                menuItemService.menuItems(categoryId, includeUnavailable && isStaff(auth))));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one menu item")
    public ResponseEntity<ApiResponse<MenuItemResponse>> get(
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean includeUnavailable,
            Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                "Menu item retrieved successfully",
                menuItemService.getMenuItem(id, includeUnavailable && isStaff(auth))));
    }

    // ---------- write (admin) ----------

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a menu item with optional images (admin only)")
    public ResponseEntity<ApiResponse<MenuItemResponse>> create(
            @RequestPart("data") @Valid MenuItemRequest request,
            @RequestPart(value = "images", required = false) List<MultipartFile> images) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                "Menu item created successfully",
                menuItemService.createMenuItem(request, images)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a menu item (admin only)")
    public ResponseEntity<ApiResponse<MenuItemResponse>> update(
            @PathVariable Long id,
            @RequestBody @Valid MenuItemRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Menu item updated successfully",
                menuItemService.updateMenuItem(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a menu item and its images (admin only)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        menuItemService.deleteMenuItem(id);
        return ResponseEntity.ok(ApiResponse.success("Menu item deleted successfully", null));
    }

    // ---------- images (admin) ----------

    @PostMapping(value = "/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Add images to a menu item (admin only)")
    public ResponseEntity<ApiResponse<MenuItemResponse>> addImages(
            @PathVariable Long id,
            @RequestPart("images") List<MultipartFile> images) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                "Images added successfully",
                menuItemService.addImages(id, images)));
    }

    @PatchMapping("/{id}/images/{imageId}/primary")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Set the primary image (admin only)")
    public ResponseEntity<ApiResponse<MenuItemResponse>> setPrimary(
            @PathVariable Long id, @PathVariable Long imageId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Primary image updated successfully",
                menuItemService.setPrimaryImage(id, imageId)));
    }

    @DeleteMapping("/{id}/images/{imageId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an image (admin only)")
    public ResponseEntity<ApiResponse<MenuItemResponse>> deleteImage(
            @PathVariable Long id, @PathVariable Long imageId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Image deleted successfully",
                menuItemService.deleteImage(id, imageId)));
    }

    // ---------- helper ----------

    private boolean isStaff(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> STAFF_ROLES.contains(a.getAuthority()));
    }
}