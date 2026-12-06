package com.restaurant.system.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryRequest {
    @NotBlank @Size(max = 60)
    private String name;
    @Min(0)
    private Integer sortOrder = 0;
    private Boolean isActive = true;
}
