package com.carbro.orders.application.port.out;

import com.carbro.orders.domain.model.Order;

public interface OrderStatusBroadcastPort {
    /**
     * Broadcasts an order status change event to all listening clients.
     */
    void broadcastStatusChange(Order order);
}
