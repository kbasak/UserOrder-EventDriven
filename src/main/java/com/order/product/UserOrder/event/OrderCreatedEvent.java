package com.order.product.UserOrder.event;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OrderCreatedEvent(
        Long orderId,
        Long userId,
        String email,
        BigDecimal price,
        Integer quantity,
        LocalDate orderDate
) {
}