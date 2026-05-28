package com.carbro.admin.application.port.in;

import com.carbro.orders.domain.model.Order;

public interface AdminOrderUseCase {
    Order reassignWorker(String orderId, String newWorkerId);
    Order forceCancelOrder(String orderId, String reason);
    Order issueManualRefund(String orderId);
}
