package com.restaurant.system.controller;

import com.restaurant.system.dto.request.AddressRequest;
import com.restaurant.system.dto.response.AddressResponse;
import com.restaurant.system.dto.response.ApiResponse;
import com.restaurant.system.service.AddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/address")
@RequiredArgsConstructor
@Tag(name = "Address", description = "Address management")
@SecurityRequirement(name = "bearerAuth")
public class AddressController {
    private final AddressService addressService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create an address (admin only)")
    public ResponseEntity<ApiResponse<AddressResponse>> create(@Valid @RequestBody AddressRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                "Address created successfully", addressService.create(request)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PUBLIC_USER','WAITER','KITCHEN_STAFF','CASHIER','ADMIN')")
    @Operation(summary = "List all addresses")
    public ResponseEntity<ApiResponse<List<AddressResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(
                "Addresses retrieved successfully", addressService.getAll()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PUBLIC_USER','WAITER','KITCHEN_STAFF','CASHIER','ADMIN')")
    @Operation(summary = "Get address by ID")
    public ResponseEntity<ApiResponse<AddressResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Address retrieved successfully", addressService.getById(id)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update an address (admin only)")
    public ResponseEntity<ApiResponse<AddressResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody AddressRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Address updated successfully", addressService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an address (admin only)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        addressService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Address deleted successfully", null));
    }
}
