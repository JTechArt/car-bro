package com.carbro.orders.infrastructure.adapter.out.websocket;

import com.carbro.orders.application.port.out.WorkerNotificationPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class StubWorkerNotificationAdapter implements WorkerNotificationPort {

    @Override
    public void notifyWorker(String workerId, String orderId) {
        log.info("[STUB NOTIFY] Worker {} notified of order {}", workerId, orderId);
    }
}
