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

    @NotNull
    private Long submittedBy;

    private String remarks;

    @NotEmpty
    private List<OrderItemRequest> items;
}
