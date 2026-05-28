package com.carbro.workers.application.port.out;

import com.carbro.workers.domain.model.WorkerProfile;

import java.util.List;

public interface NearbyWorkerQuery {
    /**
     * Returns online workers within {@code radiusKm} of the given coordinates,
     * ordered by distance ascending (nearest first).
     */
    List<WorkerProfile> findNearbyOnlineWorkers(double latitude, double longitude, double radiusKm);
}
