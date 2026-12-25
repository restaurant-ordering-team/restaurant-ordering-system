package com.restaurant.system.config;

import com.restaurant.system.enums.OrderStatus;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class OrderStatusConverter implements Converter<String, OrderStatus> {

    @Override
    public OrderStatus convert(String source) {
        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("Order status must not be blank");
        }
        return OrderStatus.valueOf(source.trim().toUpperCase(Locale.ROOT));
    }
}
