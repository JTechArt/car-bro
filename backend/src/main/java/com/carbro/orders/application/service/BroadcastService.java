package com.carbro.orders.application.service;

import com.carbro.orders.application.port.out.WorkerBroadcastPort;
import com.carbro.orders.domain.model.Order;
import com.carbro.workers.application.port.out.NearbyWorkerQuery;
import com.carbro.workers.domain.model.WorkerProfile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;

@Slf4j
@Service
public class BroadcastService {

    private final WorkerBroadcastPort workerBroadcastPort;
    private final NearbyWorkerQuery nearbyWorkerQuery;
    private final double defaultRadiusKm;

    public BroadcastService(WorkerBroadcastPort workerBroadcastPort,
                            NearbyWorkerQuery nearbyWorkerQuery,
                            @Value("${carbro.broadcast.default-radius-km:5.0}") double defaultRadiusKm) {
        this.workerBroadcastPort = workerBroadcastPort;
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
                order.getLocation().latitude(), order.getLocation().longitude(), defaultRadiusKm);
        if (nearbyWorkers.isEmpty()) {
            log.info("No nearby workers for broadcast order {}", order.getId());
            return 0;
        }
        nearbyWorkers.forEach(worker -> workerBroadcastPort.broadcastToWorker(worker.getId(), order));
        log.info("Broadcast order {} to {} workers", order.getId(), nearbyWorkers.size());
        return nearbyWorkers.size();
    }
}
