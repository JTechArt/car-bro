package com.carbro.orders.application.port.out;

import com.carbro.orders.domain.model.Order;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(String id);
    List<Order> findByClientId(String clientId);
    List<Order> findByWorkerId(String workerId);
}
