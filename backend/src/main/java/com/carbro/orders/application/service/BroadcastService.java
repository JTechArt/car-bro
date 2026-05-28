package com.carbro.orders.application.service;

import com.carbro.orders.domain.model.Order;
import com.carbro.workers.application.port.out.NearbyWorkerQuery;
import com.carbro.workers.domain.model.WorkerProfile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class BroadcastService {

    private final SimpMessagingTemplate messagingTemplate;
    private final NearbyWorkerQuery nearbyWorkerQuery;
    private final double defaultRadiusKm;

    public BroadcastService(SimpMessagingTemplate messagingTemplate,
                            NearbyWorkerQuery nearbyWorkerQuery,
                            @Value("${carbro.broadcast.default-radius-km:5.0}") double defaultRadiusKm) {
        this.messagingTemplate = messagingTemplate;
        this.nearbyWorkerQuery = nearbyWorkerQuery;
        this.defaultRadiusKm = defaultRadiusKm;
    }

    /**
     * Broadcasts a new order request to all nearby online workers.
     * Returns the number of workers notified.
     */
    public int broadcastOrder(Order order) {
        if (order.getLocation() == null) return 0;

        List<WorkerProfile> nearbyWorkers = nearbyWorkerQuery.findNearbyOnlineWorkers(
                order.getLocation().latitude(),
                order.getLocation().longitude(),
                defaultRadiusKm);

        if (nearbyWorkers.isEmpty()) {
            log.info("No nearby workers for broadcast order {}", order.getId());
            return 0;
        }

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

        nearbyWorkers.forEach(worker ->
                messagingTemplate.convertAndSendToUser(worker.getId(), "/queue/requests", payload));

        log.info("Broadcast order {} to {} workers", order.getId(), nearbyWorkers.size());
        return nearbyWorkers.size();
    }
}
