package com.rodiugurlu.orderservice.repository;

import com.rodiugurlu.orderservice.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order,Long> {
}
