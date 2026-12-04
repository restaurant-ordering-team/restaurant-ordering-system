package com.restaurant.system.Controller.auth;

import com.restaurant.system.dto.request.auth.UserRequest;
import com.restaurant.system.dto.response.ApiResponse;
import com.restaurant.system.dto.response.auth.UserResponse;
import com.restaurant.system.enums.roles.RoleUser;
import com.restaurant.system.exception.BadRequestException;
import com.restaurant.system.security.CustomUserDetailService.AppUser;
import com.restaurant.system.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Tag(name = "User", description = "User Management APIs")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @Operation(summary = "Create a new user (admin only)")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody UserRequest userRequest
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User created successfully", userService.createUser(userRequest)));
    }

    @Operation(summary = "Get my profile")
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UserResponse>> getMe(@AuthenticationPrincipal AppUser app) {
        if (app == null) {
            throw new AccessDeniedException("Authentication is required");
        }
        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully",
                userService.getUserById(app.getId())));
    }
    

    @Operation(summary = "Upload or replace a user's profile picture (admin or the user themselves)")
    @PreAuthorize("isAuthenticated()")
    @PutMapping(value = "/{id}/profile-picture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<UserResponse>> updateProfilePicture(
            @PathVariable Long id,
            @AuthenticationPrincipal AppUser actor,
            @RequestPart("file") MultipartFile file
    ) {
        requireSelfOrAdmin(actor, id);
        return ResponseEntity.ok(ApiResponse.success(
                "Profile picture uploaded successfully", userService.updateProfilePicture(id, file)));
    }

    @Operation(summary = "Get user by ID (admin or the user themselves)")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(
            @PathVariable Long id,
            @AuthenticationPrincipal AppUser actor
    ) {
        requireSelfOrAdmin(actor, id);
        return ResponseEntity.ok(ApiResponse.success(
                "User retrieved successfully", userService.getUserById(id)));
    }

    @Operation(summary = "Get all users (admin only)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success(
                "Users retrieved successfully", userService.getAllUsers()));
    }

    @Operation(summary = "Change a user's role (admin only)")
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/role")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserRole(
            @PathVariable Long id,
            @AuthenticationPrincipal AppUser actor,
            @RequestParam RoleUser role
    ) {
        if (actor != null && actor.getId().equals(id)) {
            throw new BadRequestException("Administrators cannot change their own role");
        }
        return ResponseEntity.ok(ApiResponse.success(
                "User role updated successfully", userService.updateUserRole(id, role)));
    }

    @Operation(summary = "Update user by ID (admin or the user themselves)")
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @AuthenticationPrincipal AppUser actor,
            @Valid @RequestBody UserRequest userRequest
    ) {
        requireSelfOrAdmin(actor, id);
        return ResponseEntity.ok(ApiResponse.success(
                "User updated successfully", userService.updateUser(id, userRequest)));
    }

    @Operation(summary = "Enable or disable an account (admin only)")
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/enabled")
    public ResponseEntity<ApiResponse<UserResponse>> enableAccount(
            @PathVariable Long id,
            @AuthenticationPrincipal AppUser actor,
            @RequestParam Boolean enabled
    ) {
        if (actor != null && actor.getId().equals(id) && Boolean.FALSE.equals(enabled)) {
            throw new BadRequestException("Administrators cannot disable their own account");
        }
        return ResponseEntity.ok(ApiResponse.success(
                "User access updated successfully", userService.setUserEnabled(id, enabled)));
    }

    @Operation(summary = "Clear a user's failed-login lock (admin only)")
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/unlock")
    public ResponseEntity<ApiResponse<UserResponse>> clearFailedLoginLock(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "User account unlocked successfully", userService.unlockUser(id)));
    }

    @Operation(summary = "Update the authenticated user's profile (admin or the user themselves)")
    @PreAuthorize("isAuthenticated()")
    @PatchMapping("/{id}/profile")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserProfile(
            @PathVariable Long id,
            @AuthenticationPrincipal AppUser actor,
            @Valid @RequestBody UserRequest userRequest
    ) {
        requireSelfOrAdmin(actor, id);
        return ResponseEntity.ok(ApiResponse.success(
                "User profile updated successfully", userService.updateProfile(id, userRequest)));
    }

    @Operation(summary = "Delete user by ID (admin only)")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUserById(
            @PathVariable Long id,
            @AuthenticationPrincipal AppUser actor
    ) {
        if (actor != null && actor.getId().equals(id)) {
            throw new BadRequestException("Administrators cannot delete their own account");
        }
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully", null));
    }

    private void requireSelfOrAdmin(AppUser actor, Long targetUserId) {
        if (actor == null) {
            throw new AccessDeniedException("Authentication is required");
        }
        boolean isAdmin = actor.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        if (!isAdmin && !actor.getId().equals(targetUserId)) {
            throw new AccessDeniedException("You do not have permission to access this user");
        }
    }
}
