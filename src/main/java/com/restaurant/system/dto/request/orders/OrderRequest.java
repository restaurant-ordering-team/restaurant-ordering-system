package com.restaurant.system.dto.request.orders;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.Valid;
import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OrderRequest {
    private Long sessionId;      // staff-created orders may target an exact session

    @Min(1)
    private Long tableNumber;    // guest orders resolve this to the table's open session

    private String remarks;

    @NotEmpty
    @Valid
    private List<OrderItemRequest> items;

    @AssertTrue(message = "A session ID or table number is required")
    public boolean isOrderTargetProvided() {
        return sessionId != null || tableNumber != null;
    }
}
