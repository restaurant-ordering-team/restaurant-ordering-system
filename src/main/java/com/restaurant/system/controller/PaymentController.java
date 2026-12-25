package com.restaurant.system.controller;

import com.restaurant.system.dto.request.PaymentRequest;
import com.restaurant.system.dto.response.ApiResponse;
import com.restaurant.system.entity.PaymentEntity;
import com.restaurant.system.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.security.Principal;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','CASHIER')")
    public ResponseEntity<ApiResponse<PaymentEntity>> receive(
            @Valid @RequestBody PaymentRequest request, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment recorded", paymentService.receive(request, principal.getName())));
    }

    @GetMapping("/session/{sessionId}")
    @PreAuthorize("hasAnyRole('ADMIN','CASHIER','WAITER')")
    public ResponseEntity<ApiResponse<List<PaymentEntity>>> getBySession(@PathVariable Long sessionId) {
        return ResponseEntity.ok(ApiResponse.success("Payments retrieved", paymentService.getBySession(sessionId)));
    }
}
