package com.order.product.UserOrder.controller;

import com.order.product.UserOrder.dto.CreateOrderRequest;
import com.order.product.UserOrder.dto.OrderResponse;
import com.order.product.UserOrder.entity.OrderEntity;
import com.order.product.UserOrder.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public List<OrderResponse> getOrders(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {

        return orderService.getOrders(
                startDate,
                endDate);
    }

    @GetMapping("/paged")
    public Page<OrderEntity> getOrdersPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "orderDate") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return orderService.getOrders(
                page,
                size,
                sortBy,
                direction);
    }

    @GetMapping("/user/{userId}")
    public List<OrderResponse> getOrdersByUserId(@PathVariable Long userId) {
        return orderService.getOrdersByUserId(userId);
    }

    @PostMapping
    public OrderResponse createOrder(@RequestBody CreateOrderRequest request) {
        return orderService.createOrder(request);
    }
}
