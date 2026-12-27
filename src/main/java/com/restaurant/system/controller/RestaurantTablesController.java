package com.restaurant.system.controller;

import com.restaurant.system.dto.request.RestaurantTableRequest;
import com.restaurant.system.dto.response.ApiResponse;
import com.restaurant.system.dto.response.PublicTableResponse;
import com.restaurant.system.entity.AddressEntity;
import com.restaurant.system.entity.RestaurantTablesEntity;
import com.restaurant.system.repository.AddressRepository;
import com.restaurant.system.repository.RestaurantTablesRepository;
import com.restaurant.system.enums.TablesStatus;
import com.restaurant.system.exception.BadRequestException;
import com.restaurant.system.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tables")
@RequiredArgsConstructor
public class RestaurantTablesController {
    private final RestaurantTablesRepository repository;
    private final AddressRepository addressRepository;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','WAITER','CASHIER','KITCHEN_STAFF','PUBLIC_USER')")
    public ResponseEntity<ApiResponse<List<RestaurantTablesEntity>>> list() {
        return ResponseEntity.ok(ApiResponse.success("Tables retrieved", repository.findAll()));
    }

    @GetMapping("/public")
    public ResponseEntity<ApiResponse<List<PublicTableResponse>>> publicList() {
        List<PublicTableResponse> tables = repository.findAll().stream()
                .map(table -> new PublicTableResponse(table.getTableNumber(), table.getSeats()))
                .sorted(java.util.Comparator.comparing(PublicTableResponse::tableNumber))
                .toList();
        return ResponseEntity.ok(ApiResponse.success("Public tables retrieved", tables));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RestaurantTablesEntity>> create(
            @Valid @RequestBody RestaurantTableRequest request) {
        AddressEntity address = addressRepository.findById(request.getAddressId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Address not found with id: " + request.getAddressId()));
        if (repository.existsByAddressIdAndTableNumber(request.getAddressId(), request.getTableNumber())) {
            throw new BadRequestException("Table number already exists in this dining area");
        }

        RestaurantTablesEntity table = RestaurantTablesEntity.builder()
                .address(address)
                .tableNumber(request.getTableNumber())
                .seats(request.getSeats())
                .status(TablesStatus.AVAILABLE)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                "Table created successfully", repository.save(table)));
    }
}
