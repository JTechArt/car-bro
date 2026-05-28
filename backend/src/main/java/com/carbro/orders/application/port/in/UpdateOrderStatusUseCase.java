package com.carbro.orders.application.port.in;

import com.carbro.orders.domain.model.Order;
import com.carbro.orders.domain.model.OrderStatus;

public interface UpdateOrderStatusUseCase {
    Order updateStatus(String orderId, OrderStatus newStatus);
    Order assignWorker(String orderId, String workerId);
    Order completeOrder(String orderId);
}
