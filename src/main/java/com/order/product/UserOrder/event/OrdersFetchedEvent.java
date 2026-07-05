package com.order.product.UserOrder.event;

import java.time.LocalDate;

public record OrdersFetchedEvent(
        LocalDate startDate,
        LocalDate endDate,
        int totalOrders
) {
}
