package com.carbro.orders.infrastructure.adapter.out.websocket;

import com.carbro.orders.application.port.out.OrderStatusBroadcastPort;
import com.carbro.orders.domain.model.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderStatusWebSocketBroadcaster implements OrderStatusBroadcastPort {

    private final SimpMessagingTemplate messagingTemplate;

    public void broadcastStatusChange(Order order) {
        Map<String, Object> payload = Map.of(
                "orderId", order.getId(),
                "status", order.getStatus().name(),
                "workerId", order.getWorkerId() != null ? order.getWorkerId() : ""
        );
        messagingTemplate.convertAndSend("/topic/order/" + order.getId() + "/status", payload);
        log.debug("Broadcast status {} for order {}", order.getStatus(), order.getId());
    }
}
