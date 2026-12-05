package com.restaurant.system.dto.request;

import com.restaurant.system.enums.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentRequest {
    @NotNull
    private Long sessionId;
    @NotNull
    private Long receivedBy;
    @NotNull
    private PaymentMethod method;
    @NotNull @DecimalMin(value = "0.01") @Digits(integer = 8, fraction = 2)
    private BigDecimal amount;
    @NotNull @DecimalMin(value = "0.00") @Digits(integer = 8, fraction = 2)
    private BigDecimal amountTendered;
    @Size(max = 60)
    private String paymentReference;
}
