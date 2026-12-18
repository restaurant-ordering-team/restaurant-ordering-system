package com.restaurant.system.controller;

import com.restaurant.system.dto.response.ApiResponse;
import com.restaurant.system.entity.RestaurantTablesEntity;
import com.restaurant.system.repository.RestaurantTablesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tables")
@RequiredArgsConstructor
public class RestaurantTablesController {
    private final RestaurantTablesRepository repository;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','WAITER','CASHIER','KITCHEN_STAFF','PUBLIC_USER')")
    public ResponseEntity<ApiResponse<List<RestaurantTablesEntity>>> list() {
        return ResponseEntity.ok(ApiResponse.success("Tables retrieved", repository.findAll()));
    }
}
