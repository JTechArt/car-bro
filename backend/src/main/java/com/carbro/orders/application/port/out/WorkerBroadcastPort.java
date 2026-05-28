package com.carbro.orders.application.port.out;

import com.carbro.orders.domain.model.Order;

public interface WorkerBroadcastPort {
    /**
     * Broadcasts a new order request to a specific worker.
     * @param workerId the worker to notify
     * @param order the order being broadcast
     */
    void broadcastToWorker(String workerId, Order order);
}
