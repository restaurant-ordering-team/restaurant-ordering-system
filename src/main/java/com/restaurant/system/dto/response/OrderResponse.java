package com.restaurant.system.dto.response;

import com.restaurant.system.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Component
@Builder
public class OrderResponse {
    private Long id;
    private Long sessionId;
    private Long submittedBy;
    private OrderStatus status;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime submittedAt;

    private BigDecimal totalAmount;
    private List<OrderItemResponse> items;
}
