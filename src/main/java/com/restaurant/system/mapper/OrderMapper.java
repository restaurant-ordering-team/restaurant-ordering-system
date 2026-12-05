package com.restaurant.system.mapper;

import com.restaurant.system.dto.response.OrderItemResponse;
import com.restaurant.system.dto.response.OrderResponse;
import com.restaurant.system.entity.OrderEntity;
import com.restaurant.system.entity.OrderItemEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@AllArgsConstructor
@NoArgsConstructor
@Data
public class OrderMapper {
    public OrderItemResponse toOrderItemResponse(OrderItemEntity item){
        BigDecimal lineTotal = item.getPriceAtPurchase().multiply(
                BigDecimal.valueOf(item.getQuantity()));
        return OrderItemResponse.builder()
                .id(item.getId())
                .menuItemId(item.getMenuItemId())
                .menuItemName(item.getMenuItem())
                .quantity(item.getQuantity())
                .priceAtPurchase(item.getPriceAtPurchase())
                .lineTotal(lineTotal)
                .status(item.getStatus())
                .remark(item.getRemark())
                .cancelReason(item.getCancelReason())
                .canceledAt(item.getCanceledAt()).build();
    }
    public OrderResponse toResponse(OrderEntity order){
        List<OrderItemEntity>  itemResponse = order.getItems().stream()
                .map(this::toOrderItemResponse)
                .toList();
        BigDecimal total = itemResponse.stream()
                .map(OrderItemResponse::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return OrderResponse.builder()
                .id(order.getId()).sessionId(order.getSession().getId())
                .submittedBy(order.getSubmittedBy().getId())
                .status(order.getStatus())
                .remarks(order.getRemarks()).createdAt(order.getCreatedAt())
                .submittedAt(order.getSubmittedAt())
                .totalAmount(total)
                .items(itemResponse)
                .build();
    }
}
