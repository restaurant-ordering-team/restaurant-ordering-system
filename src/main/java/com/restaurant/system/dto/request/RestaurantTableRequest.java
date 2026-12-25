package com.restaurant.system.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RestaurantTableRequest {
    @NotNull
    private Long addressId;

    @NotNull @Min(1)
    private Long tableNumber;

    @NotNull @Min(1)
    private Long seats;
}
