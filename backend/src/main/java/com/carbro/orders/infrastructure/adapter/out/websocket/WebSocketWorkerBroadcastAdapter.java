package com.carbro.orders.infrastructure.adapter.out.websocket;

import com.carbro.orders.application.port.out.WorkerBroadcastPort;
import com.carbro.orders.domain.model.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketWorkerBroadcastAdapter implements WorkerBroadcastPort {

    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public void broadcastToWorker(String workerId, Order order) {
        Map<String, Object> payload = Map.of(
                "orderId", order.getId(),
                "serviceId", order.getServiceId(),
                "totalPrice", order.getTotalPrice(),
                "location", Map.of(
                        "address", order.getLocation().address(),
                        "latitude", order.getLocation().latitude(),
                        "longitude", order.getLocation().longitude()
                )
        );
        messagingTemplate.convertAndSendToUser(workerId, "/queue/requests", payload);
        log.debug("Broadcast order {} to worker {}", order.getId(), workerId);
    }
}
