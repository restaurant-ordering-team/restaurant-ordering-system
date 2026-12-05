package com.restaurant.system.controller.auth;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "TestController", description = "Role-based test endpoints")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequiredArgsConstructor
public class TestController {
    @GetMapping("/user/profile")
    @PreAuthorize("hasAnyRole('PUBLIC_USER', 'WAITER', 'KITCHEN_STAFF', 'CASHIER', 'ADMIN')")
    @Operation(summary = "User profile endpoint (accessible by authenticated users and ADMIN)")
    public ResponseEntity<?> getUserProfile(Authentication authentication) {
        return ResponseEntity.ok(Map.of(
                "message", "Welcome to User Profile!",
                "user", authentication.getName(),
                "authorities", authentication.getAuthorities()
        ));
    }

    @GetMapping("/admin/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin dashboard endpoint (accessible by ADMIN only)")
    public ResponseEntity<?> getAdminDashboard(Authentication authentication) {
        return ResponseEntity.ok(Map.of(
                "message", "Welcome to Admin Dashboard!",
                "user", authentication.getName(),
                "authorities", authentication.getAuthorities()
        ));
    }
}
