package com.restaurant.system.mapper;

import com.restaurant.system.dto.response.MenuItemResponse;
import com.restaurant.system.entity.MenuItemEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class MenuItemMapper {
    public MenuItemResponse toMenuResponse(MenuItemEntity menuItemEntity) {

    }
}
