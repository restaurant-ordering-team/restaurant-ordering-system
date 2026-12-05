package com.restaurant.system.dto.request.orders;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OrderItemCancelRequest {
    @NotNull
    private Long cancelBy;

    @NotNull
    private String cancelReason;

}
