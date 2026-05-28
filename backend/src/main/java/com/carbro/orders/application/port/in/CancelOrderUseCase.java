package com.carbro.orders.application.port.in;

import com.carbro.orders.domain.model.Order;

public interface CancelOrderUseCase {
    Order cancelOrder(String orderId, String requesterId, String reason);
}
