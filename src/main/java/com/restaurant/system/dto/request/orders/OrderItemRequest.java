package com.restaurant.system.dto.request.orders;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Component
public class OrderItemRequest {

    @NotNull
    private Long menuItemId;

    @NotNull @Min(1)
    private Long quantity;

    private String remarks;
}