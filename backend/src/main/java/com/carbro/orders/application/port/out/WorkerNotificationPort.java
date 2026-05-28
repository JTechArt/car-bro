package com.carbro.orders.application.port.out;

public interface WorkerNotificationPort {
    void notifyWorker(String workerId, String orderId);
}
