package com.order.product.UserOrder.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    private String username;

    private String email;

    private Long orderId;

    private BigDecimal price;

    private Integer quantity;

    private LocalDate orderDate;
}