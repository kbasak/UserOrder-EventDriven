package com.order.product.UserOrder.repository;

import com.order.product.UserOrder.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}