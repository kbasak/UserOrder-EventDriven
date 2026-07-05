package com.order.product.UserOrder.repository;

import com.order.product.UserOrder.dto.OrderResponse;
import com.order.product.UserOrder.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    @Query("""
            SELECT new com.order.product.UserOrder.dto.OrderResponse(
                    u.username,
                    u.email,
                    o.orderId,
                    o.price,
                    o.quantity,
                    o.orderDate
            )
            FROM OrderEntity o
            JOIN o.user u
            WHERE o.orderDate BETWEEN :startDate AND :endDate
            """)
    List<OrderResponse> findOrdersBetweenDates(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("""
            SELECT new com.order.product.UserOrder.dto.OrderResponse(
                    u.username,
                    u.email,
                    o.orderId,
                    o.price,
                    o.quantity,
                    o.orderDate
            )
            FROM OrderEntity o
            JOIN o.user u
            WHERE u.userId = :userId
            ORDER BY o.orderDate DESC
            """)
    List<OrderResponse> findOrdersByUserId(
            @Param("userId") Long userId);
}
