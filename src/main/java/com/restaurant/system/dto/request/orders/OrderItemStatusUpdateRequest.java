package com.restaurant.system.dto.request.orders;

import com.restaurant.system.enums.ItemStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OrderItemStatusUpdateRequest {
    @NotNull
    private ItemStatus status;

    @NotNull
    private Long statusBy;
}
