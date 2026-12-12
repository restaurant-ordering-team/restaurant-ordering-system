package com.restaurant.system.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class MenuItemRequest {
    @NotNull
    private Long categoryId;
    @NotBlank @Size(max = 100)
    private String name;

    @Size(max = 255)
    private String description;

    @NotNull @DecimalMin("0.00") @Digits(integer = 8, fraction = 2)
    private BigDecimal price;

    @NotNull
    private Boolean isAvailable = true;

}
