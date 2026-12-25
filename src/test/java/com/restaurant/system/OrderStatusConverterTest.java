package com.restaurant.system;

import com.restaurant.system.config.OrderStatusConverter;
import com.restaurant.system.enums.OrderStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderStatusConverterTest {

    private final OrderStatusConverter converter = new OrderStatusConverter();

    @Test
    void convertsOrderStatusesWithoutCaseSensitivity() {
        assertEquals(OrderStatus.PREPARING, converter.convert("preparing"));
        assertEquals(OrderStatus.READY, converter.convert("Ready"));
        assertEquals(OrderStatus.CANCELED, converter.convert(" CANCELED "));
    }
}
