package com.carbro.orders.application.service;

import com.carbro.orders.application.port.out.WorkerNotificationPort;
import com.carbro.orders.domain.model.OrderLocation;
import com.carbro.workers.application.port.out.NearbyWorkerQuery;
import com.carbro.workers.domain.model.WorkerProfile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class AutoAssignService {

    private final NearbyWorkerQuery nearbyWorkerQuery;
    private final WorkerNotificationPort workerNotificationPort;
    private final int maxAttempts;
    private final double searchRadiusKm;

    public AutoAssignService(NearbyWorkerQuery nearbyWorkerQuery,
                             WorkerNotificationPort workerNotificationPort,
                             @Value("${carbro.auto-assign.max-attempts:2}") int maxAttempts,
                             @Value("${carbro.auto-assign.radius-km:5.0}") double searchRadiusKm) {
        this.nearbyWorkerQuery = nearbyWorkerQuery;
        this.workerNotificationPort = workerNotificationPort;
        this.maxAttempts = maxAttempts;
        this.searchRadiusKm = searchRadiusKm;
    }

    /**
     * Attempts to find and notify one nearby worker, excluding already-tried workers.
     * Returns true if a worker was notified, false if none found.
     */
    public boolean attemptAutoAssign(String orderId, OrderLocation location, List<String> excludeWorkerIds) {
        List<WorkerProfile> nearby = nearbyWorkerQuery.findNearbyOnlineWorkers(
                location.latitude(), location.longitude(), searchRadiusKm);

        WorkerProfile target = nearby.stream()
                .filter(w -> !excludeWorkerIds.contains(w.getId()))
                .findFirst()
                .orElse(null);

        if (target == null) {
            log.info("No nearby workers available for order {}", orderId);
            return false;
        }

        workerNotificationPort.notifyWorker(target.getId(), orderId);
        log.info("Auto-assigned order {} to worker {}", orderId, target.getId());
        return true;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }
}
