package com.order.product.UserOrder.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Order details returned by the API")
public class OrderResponse {

    @Schema(description = "Name of the user who placed the order", example = "Kausik")
    private String username;

    @Schema(description = "Email of the user who placed the order", example = "kausik@example.com")
    private String email;

    @Schema(description = "Order ID", example = "101")
    private Long orderId;

    @Schema(description = "Single item price", example = "499.99")
    private BigDecimal price;

    @Schema(description = "Order quantity", example = "2")
    private Integer quantity;

    @Schema(description = "Order date in yyyy-MM-dd format", example = "2026-07-10")
    private LocalDate orderDate;
}
