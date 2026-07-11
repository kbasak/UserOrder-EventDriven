package com.order.product.UserOrder.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Request body for creating an order")
public record CreateOrderRequest(
        @Schema(description = "User ID that owns the order", example = "1")
        Long userId,
        @Schema(description = "Single item price", example = "499.99")
        BigDecimal price,
        @Schema(description = "Order quantity", example = "2")
        Integer quantity,
        @Schema(description = "Order date in yyyy-MM-dd format", example = "2026-07-10")
        LocalDate orderDate
) {
}
