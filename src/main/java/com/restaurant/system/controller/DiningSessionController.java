package com.restaurant.system.controller;

import com.restaurant.system.dto.request.DiningSessionRequest;
import com.restaurant.system.dto.request.SessionBillRequest;
import com.restaurant.system.dto.response.ApiResponse;
import com.restaurant.system.entity.DiningSessionEntity;
import com.restaurant.system.enums.SessionStatus;
import com.restaurant.system.service.DiningSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dining-sessions")
@RequiredArgsConstructor
public class DiningSessionController {
    private final DiningSessionService service;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','WAITER')")
    public ResponseEntity<ApiResponse<DiningSessionEntity>> open(@Valid @RequestBody DiningSessionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Dining session opened", service.open(request)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','WAITER','CASHIER','KITCHEN_STAFF')")
    public ResponseEntity<ApiResponse<List<DiningSessionEntity>>> list(
            @RequestParam(required = false) SessionStatus status,
            @RequestParam(required = false) Long tableId) {
        return ResponseEntity.ok(ApiResponse.success("Dining sessions retrieved", service.list(status, tableId)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','WAITER','CASHIER','KITCHEN_STAFF')")
    public ResponseEntity<ApiResponse<DiningSessionEntity>> get(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Dining session retrieved", service.get(id)));
    }

    @PostMapping("/{id}/bill")
    @PreAuthorize("hasAnyRole('ADMIN','WAITER','CASHIER')")
    public ResponseEntity<ApiResponse<DiningSessionEntity>> bill(@PathVariable Long id,
            @Valid @RequestBody SessionBillRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Dining session billed", service.bill(id, request)));
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("hasAnyRole('ADMIN','CASHIER')")
    public ResponseEntity<ApiResponse<DiningSessionEntity>> close(@PathVariable Long id,
            @RequestParam Long closedBy) {
        return ResponseEntity.ok(ApiResponse.success("Dining session closed", service.close(id, closedBy)));
    }
}
