package com.restaurant.system.dto.response;


import com.restaurant.system.enums.ItemStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class OrderItemResponse {
    private Long id;
    private Long menuItemId;
    private String menuItemName;
    private Long quantity;
    private BigDecimal priceAtPurchase;
    private BigDecimal lineTotal;
    private ItemStatus status;
    private String remark;
    private String cancelReason;
    private LocalDateTime canceledAt;

}
