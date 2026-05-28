package com.carbro.workers.application.port.in;

import com.carbro.workers.domain.model.WorkerProfile;
import java.util.List;

public interface GetNearbyWorkersUseCase {
    List<WorkerProfile> getNearbyWorkers(double latitude, double longitude, double radiusKm);
}
