package com.demo.domain.repository;

import com.demo.domain.model.Order;

import java.util.Optional;

public interface OrderRepository {
    void save(Order order);
    Optional<Order> findByOrderId(String orderId);
}
