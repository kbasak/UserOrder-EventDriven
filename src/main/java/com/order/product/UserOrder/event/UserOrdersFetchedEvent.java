package com.order.product.UserOrder.event;

import com.order.product.UserOrder.dto.OrderResponse;

import java.util.List;

public record UserOrdersFetchedEvent(
        Long userId,
        int totalOrders,
        List<OrderResponse> orders
) {
}
