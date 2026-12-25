package com.restaurant.system.dto.request.orders;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OrderRequest {
    @NotNull
    private Long sessionId;      // must be exactly "sessionId"

    private String remarks;

    @NotEmpty
    private List<OrderItemRequest> items;
}
