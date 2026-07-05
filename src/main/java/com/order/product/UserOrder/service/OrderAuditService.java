package com.order.product.UserOrder.service;

import com.order.product.UserOrder.event.OrderCreatedEvent;
import com.order.product.UserOrder.event.OrdersFetchedEvent;
import com.order.product.UserOrder.event.UserOrdersFetchedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@Slf4j
public class OrderAuditService {

    public void recordOrdersFetched(OrdersFetchedEvent event) {
        log.info(
                "AUDIT: Orders fetched between {} and {}. Count: {}. Recorded on: {}",
                event.startDate(),
                event.endDate(),
                event.totalOrders(),
                LocalDate.now());
    }

    public void recordOrderCreated(OrderCreatedEvent event) {
        log.info(
                "AUDIT: Order created. orderId={}, userId={}, email={}, price={}, quantity={}, orderDate={}",
                event.orderId(),
                event.userId(),
                event.email(),
                event.price(),
                event.quantity(),
                event.orderDate());
    }

    public void recordUserOrdersFetched(UserOrdersFetchedEvent event) {
        log.info(
                "AUDIT: Orders fetched for userId={}. Count: {}. Recorded on: {}",
                event.userId(),
                event.totalOrders(),
                LocalDate.now());
    }
}
