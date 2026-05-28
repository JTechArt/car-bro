package com.carbro.orders.application.port.in;

import com.carbro.orders.domain.model.Order;
import java.util.List;
import java.util.Optional;

public interface QueryOrderUseCase {
    Optional<Order> findById(String orderId);
    List<Order> findByClientId(String clientId);
    List<Order> findByWorkerId(String workerId);
}
