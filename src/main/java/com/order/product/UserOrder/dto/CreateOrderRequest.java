package com.order.product.UserOrder.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateOrderRequest(
        Long userId,
        BigDecimal price,
        Integer quantity,
        LocalDate orderDate
) {
}