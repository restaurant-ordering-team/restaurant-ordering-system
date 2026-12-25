package com.restaurant.system.controller;
import com.restaurant.system.dto.request.orders.OrderItemCancelRequest;
import com.restaurant.system.dto.request.orders.OrderItemStatusUpdateRequest;
import com.restaurant.system.dto.request.orders.OrderRequest;
import com.restaurant.system.dto.response.ApiResponse;
import com.restaurant.system.dto.response.OrderItemResponse;
import com.restaurant.system.dto.response.OrderResponse;
import com.restaurant.system.enums.OrderStatus;
import com.restaurant.system.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // ---------- Order ----------

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','WAITER','PUBLIC_USER')")
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            @Valid @RequestBody OrderRequest request, Principal principal) {
        OrderResponse data = orderService.placeOrder(request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Order placed successfully", data));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','WAITER','KITCHEN_STAFF','CASHIER','PUBLIC_USER')")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Order retrieved", orderService.getOrder(id)));
    }

    @GetMapping("/session/{sessionId}")
    @PreAuthorize("hasAnyRole('ADMIN','WAITER','KITCHEN_STAFF','CASHIER','PUBLIC_USER')")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrdersBySession(@PathVariable Long sessionId) {
        return ResponseEntity.ok(ApiResponse.success("Orders retrieved", orderService.getOrdersBySession(sessionId)));
    }

    @GetMapping("/mine")
    @PreAuthorize("hasAnyRole('ADMIN','WAITER','KITCHEN_STAFF','CASHIER','PUBLIC_USER')")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getMyOrders(Principal principal) {
        return ResponseEntity.ok(ApiResponse.success("Your orders retrieved", orderService.getOrdersByUser(principal.getName())));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','WAITER','KITCHEN_STAFF')")
    public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(@PathVariable Long id,
                                                                   @RequestParam OrderStatus status) {
        return ResponseEntity.ok(ApiResponse.success("Order status updated",
                orderService.updateOrderStatus(id, status)));
    }

    // ---------- Order items ----------

    @PatchMapping("/{orderId}/items/{itemId}/status")
    @PreAuthorize("hasAnyRole('ADMIN','WAITER','KITCHEN_STAFF')")
    public ResponseEntity<ApiResponse<OrderItemResponse>> updateItemStatus(
            @PathVariable Long orderId,
            @PathVariable Long itemId,
            @Valid @RequestBody OrderItemStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Item status updated",
                orderService.updateItemStatus(orderId, itemId, request)));
    }

    @PatchMapping("/{orderId}/items/{itemId}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN','WAITER')")
    public ResponseEntity<ApiResponse<OrderItemResponse>> cancelItem(
            @PathVariable Long orderId,
            @PathVariable Long itemId,
            @Valid @RequestBody OrderItemCancelRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Item cancelled",
                orderService.cancelItem(orderId, itemId, request)));
    }
}
