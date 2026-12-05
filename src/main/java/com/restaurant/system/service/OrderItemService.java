package com.restaurant.system.service;

import com.restaurant.system.dto.request.orders.OrderItemCancelRequest;
import com.restaurant.system.dto.request.orders.OrderItemStatusUpdateRequest;
import com.restaurant.system.dto.response.OrderItemResponse;

public  interface OrderItemService {
    OrderItemResponse updateItemStatus(Long orderItemId, OrderItemStatusUpdateRequest request);
    OrderItemResponse cancelItem(Long orderItemId, OrderItemCancelRequest request);
}