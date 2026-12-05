package com.restaurant.system.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SessionBillRequest {
    @DecimalMin("0.00")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @DecimalMin("0.0000")
    @DecimalMax("1.0000")
    @Digits(integer = 1, fraction = 4)
    private BigDecimal taxRate = BigDecimal.ZERO;
}
