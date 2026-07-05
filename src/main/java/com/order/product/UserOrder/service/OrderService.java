package com.order.product.UserOrder.service;

import com.order.product.UserOrder.dto.CreateOrderRequest;
import com.order.product.UserOrder.dto.OrderResponse;
import com.order.product.UserOrder.entity.OrderEntity;
import com.order.product.UserOrder.entity.User;
import com.order.product.UserOrder.event.OrderCreatedEvent;
import com.order.product.UserOrder.event.OrdersFetchedEvent;
import com.order.product.UserOrder.event.UserOrdersFetchedEvent;
import com.order.product.UserOrder.repository.OrderRepository;
import com.order.product.UserOrder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrders(
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date");
        }

        List<OrderResponse> orders = orderRepository.findOrdersBetweenDates(
                startDate,
                endDate);

        eventPublisher.publishEvent(new OrdersFetchedEvent(
                startDate,
                endDate,
                orders.size()));

        return orders;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found with id: " + request.userId()));

        OrderEntity order = new OrderEntity();
        order.setUser(user);
        order.setPrice(request.price());
        order.setQuantity(request.quantity());
        order.setOrderDate(request.orderDate());

        OrderEntity savedOrder = orderRepository.save(order);

        eventPublisher.publishEvent(new OrderCreatedEvent(
                savedOrder.getOrderId(),
                user.getUserId(),
                user.getEmail(),
                savedOrder.getPrice(),
                savedOrder.getQuantity(),
                savedOrder.getOrderDate()));

        return new OrderResponse(savedOrder.getUser().getUsername(),
                                savedOrder.getUser().getEmail(),
                                savedOrder.getOrderId(),
                                savedOrder.getPrice(),
                                savedOrder.getQuantity(),
                                savedOrder.getOrderDate());
    }

    public Page<OrderEntity> getOrders(
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable =
                PageRequest.of(page, size, sort);

        return orderRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUserId(Long userId) {
        List<OrderResponse> orders = orderRepository.findOrdersByUserId(userId);

        if (!orders.isEmpty()) {
            eventPublisher.publishEvent(new UserOrdersFetchedEvent(
                    userId,
                    orders.size(),
                    orders));
        }

        return orders;
    }
}
