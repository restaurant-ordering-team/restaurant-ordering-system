package com.restaurant.system.dto.request;

import com.restaurant.system.entity.OrderItemEntity;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;
import org.springframework.stereotype.Component;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Component
public class OrderRequest {
    @NotNull
    private String sessionId;

    @NotNull
    private Long submittedBy;

    @Length(min = 1, max = 100)
    private String remarks;

    @NotEmpty
    private List<OrderItemEntity> items;

}
