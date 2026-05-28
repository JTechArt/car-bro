package com.carbro.workers.application.service;

import com.carbro.shared.domain.exception.DomainException;
import com.carbro.shared.domain.exception.NotFoundException;
import com.carbro.workers.application.port.in.GetNearbyWorkersUseCase;
import com.carbro.workers.application.port.in.RegisterWorkerUseCase;
import com.carbro.workers.application.port.in.UpdateLocationUseCase;
import com.carbro.workers.application.port.in.UpdateOnlineStatusUseCase;
import com.carbro.workers.application.port.out.NearbyWorkerQuery;
import com.carbro.workers.application.port.out.WorkerProfileRepository;
import com.carbro.workers.domain.model.GeoLocation;
import com.carbro.workers.domain.model.OnlineStatus;
import com.carbro.workers.domain.model.WorkerProfile;
import com.carbro.workers.domain.model.WorkerStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkerService implements RegisterWorkerUseCase, UpdateOnlineStatusUseCase, UpdateLocationUseCase, GetNearbyWorkersUseCase {

    private final WorkerProfileRepository workerProfileRepository;
    private final NearbyWorkerQuery nearbyWorkerQuery;

    public WorkerService(WorkerProfileRepository workerProfileRepository, NearbyWorkerQuery nearbyWorkerQuery) {
        this.workerProfileRepository = workerProfileRepository;
        this.nearbyWorkerQuery = nearbyWorkerQuery;
    }

    @Override
    public WorkerProfile registerWorker(String userId, String name, String phone, String idPhotoUrl) {
        // Idempotency: return existing profile if already registered
        return workerProfileRepository.findByUserId(userId).orElseGet(() -> {
            WorkerProfile profile = new WorkerProfile(null, userId, WorkerStatus.PENDING_APPROVAL,
                    OnlineStatus.OFFLINE, new GeoLocation(0, 0), 0.0, 0, 0, 0, idPhotoUrl);
            return workerProfileRepository.save(profile);
        });
    }

    @Override
    public void updateOnlineStatus(String userId, boolean online) {
        WorkerProfile profile = workerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Worker profile not found"));

        if (online) {
            if (profile.getWorkerStatus() == WorkerStatus.SUSPENDED
                    || profile.getWorkerStatus() == WorkerStatus.PENDING_APPROVAL
                    || profile.getWorkerStatus() == WorkerStatus.REJECTED) {
                throw new DomainException("Cannot go online with status: " + profile.getWorkerStatus());
            }
            // Must use /me/reactivate endpoint to come back from AUTO_OFFLINED
            if (profile.getOnlineStatus() == OnlineStatus.AUTO_OFFLINED) {
                throw new DomainException("Cannot go online: please use the reactivate endpoint to come back online after being auto-offlined");
            }
        }

        OnlineStatus newStatus = online ? OnlineStatus.ONLINE : OnlineStatus.OFFLINE;
        workerProfileRepository.save(profile.withOnlineStatus(newStatus));
    }

    @Override
    public void updateLocation(String userId, double latitude, double longitude) {
        WorkerProfile profile = workerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Worker profile not found"));
        workerProfileRepository.save(profile.withLocation(new GeoLocation(latitude, longitude)));
    }

    @Override
    public List<WorkerProfile> getNearbyWorkers(double latitude, double longitude, double radiusKm) {
        return nearbyWorkerQuery.findNearbyOnlineWorkers(latitude, longitude, radiusKm);
    }
}
