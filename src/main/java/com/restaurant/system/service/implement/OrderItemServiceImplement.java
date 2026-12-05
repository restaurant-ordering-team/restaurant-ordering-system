package com.restaurant.system.service.implement;

import com.restaurant.system.dto.request.orders.OrderItemCancelRequest;
import com.restaurant.system.dto.request.orders.OrderItemStatusUpdateRequest;
import com.restaurant.system.dto.response.OrderItemResponse;
import com.restaurant.system.service.OrderItemService;

public class OrderItemServiceImplement implements OrderItemService {
    @Override
    public OrderItemResponse updateItemStatus(Long orderItemId, OrderItemStatusUpdateRequest request) {
        return null;
    }

    @Override
    public OrderItemResponse cancelItem(Long orderItemId, OrderItemCancelRequest request) {
        return null;
    }
}
