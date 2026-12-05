package com.restaurant.system.service;


import com.restaurant.system.dto.request.OrderRequest;
import com.restaurant.system.dto.response.OrderResponse;
import com.restaurant.system.enums.OrderStatus;

import java.util.List;

public interface OrderService {
    OrderResponse placeOrder(OrderRequest request);
    OrderResponse getOrder(Long orderId);
    List<OrderResponse> getOrdersBySession(Long sessionId);
    OrderResponse updateOrderStatus(Long orderId, OrderStatus status);
}