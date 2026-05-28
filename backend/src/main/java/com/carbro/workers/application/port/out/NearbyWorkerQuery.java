package com.carbro.workers.application.port.out;

import com.carbro.workers.domain.model.WorkerProfile;

import java.util.List;

public interface NearbyWorkerQuery {
    List<WorkerProfile> findNearbyOnlineWorkers(double latitude, double longitude, double radiusKm);
}
