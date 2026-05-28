package com.carbro.orders.infrastructure.adapter.out.websocket;

import com.carbro.orders.application.port.out.WorkerNotificationPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketWorkerNotificationAdapter implements WorkerNotificationPort {

    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public void notifyWorker(String workerId, String orderId) {
        Map<String, String> payload = Map.of("type", "ORDER_REQUEST", "orderId", orderId);
        messagingTemplate.convertAndSendToUser(workerId, "/queue/requests", payload);
        log.info("Notified worker {} of order request {}", workerId, orderId);
    }
}
