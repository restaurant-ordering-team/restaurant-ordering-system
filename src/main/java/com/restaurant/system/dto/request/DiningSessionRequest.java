package com.restaurant.system.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DiningSessionRequest {
    @NotNull @Min(1)
    private Long tableId;
    @NotNull @Min(1)
    private Long openedBy;
    @Min(1)
    private Integer guestCount;
}
