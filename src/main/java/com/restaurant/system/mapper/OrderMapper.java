package com.restaurant.system.mapper;

import com.restaurant.system.dto.response.OrderItemResponse;
import com.restaurant.system.dto.response.OrderResponse;
import com.restaurant.system.entity.OrderEntity;
import com.restaurant.system.entity.OrderItemEntity;
import com.restaurant.system.enums.ItemStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class OrderMapper {

    public OrderItemResponse toItemResponse(OrderItemEntity item) {
        BigDecimal lineTotal = item.getPriceAtPurchase()
                .multiply(BigDecimal.valueOf(item.getQuantity()));

        return OrderItemResponse.builder()
                .id(item.getId())
                .menuItemId(item.getMenuItemId())
                .menuItemName(item.getMenuItem().getName())
                .quantity(item.getQuantity())
                .priceAtPurchase(item.getPriceAtPurchase())
                .lineTotal(lineTotal)
                .status(item.getStatus())
                .remark(item.getRemark())
                .cancelReason(item.getCancelReason())
                .canceledAt(item.getCanceledAt())
                .build();
    }

    public OrderResponse toResponse(OrderEntity order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(this::toItemResponse)
                .toList();

        // Cancelled items should not count toward the bill
        BigDecimal total = itemResponses.stream()
                .filter(i -> i.getStatus() != ItemStatus.CANCELED)
                .map(OrderItemResponse::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return OrderResponse.builder()
                .id(order.getId())
                .sessionId(order.getSession().getId())
                .submittedBy(order.getSubmittedBy() == null ? null : order.getSubmittedBy().getId())
                .status(order.getStatus())
                .remarks(order.getRemarks())
                .createdAt(order.getCreatedAt())
                .submittedAt(order.getSubmittedAt())
                .totalAmount(total)
                .items(itemResponses)
                .build();
    }
}
