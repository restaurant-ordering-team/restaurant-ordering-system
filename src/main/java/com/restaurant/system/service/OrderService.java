package com.restaurant.system.service;


import com.restaurant.system.dto.request.orders.OrderItemCancelRequest;
import com.restaurant.system.dto.request.orders.OrderItemStatusUpdateRequest;
import com.restaurant.system.dto.request.orders.OrderRequest;
import com.restaurant.system.dto.response.OrderItemResponse;
import com.restaurant.system.dto.response.OrderResponse;
import com.restaurant.system.enums.OrderStatus;

import java.util.List;

public interface OrderService {
    OrderResponse placeOrder(OrderRequest request, String submittedByUsername);
    OrderResponse getOrder(Long orderId);
    List<OrderResponse> getOrdersBySession(Long sessionId);
    List<OrderResponse> getOrdersByUser(String username);
    OrderResponse updateOrderStatus(Long orderId, OrderStatus status);


    // Order items
    OrderItemResponse updateItemStatus(Long orderId, Long itemId, OrderItemStatusUpdateRequest request);
    OrderItemResponse cancelItem(Long orderId, Long itemId, OrderItemCancelRequest request);
}
