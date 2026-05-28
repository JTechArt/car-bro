package com.carbro.workers.application.service;

import com.carbro.shared.domain.exception.DomainException;
import com.carbro.shared.domain.exception.NotFoundException;
import com.carbro.workers.application.port.in.RegisterWorkerUseCase;
import com.carbro.workers.application.port.in.UpdateLocationUseCase;
import com.carbro.workers.application.port.in.UpdateOnlineStatusUseCase;
import com.carbro.workers.application.port.out.WorkerProfileRepository;
import com.carbro.workers.domain.model.GeoLocation;
import com.carbro.workers.domain.model.OnlineStatus;
import com.carbro.workers.domain.model.WorkerProfile;
import com.carbro.workers.domain.model.WorkerStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WorkerService implements RegisterWorkerUseCase, UpdateOnlineStatusUseCase, UpdateLocationUseCase {

    private final WorkerProfileRepository workerProfileRepository;

    @Override
    public WorkerProfile registerWorker(String userId, String name, String phone, String idPhotoUrl) {
        WorkerProfile profile = new WorkerProfile(null, userId, WorkerStatus.PENDING_APPROVAL,
                OnlineStatus.OFFLINE, new GeoLocation(0, 0), 0.0, 0, 0, 0, idPhotoUrl);
        return workerProfileRepository.save(profile);
    }

    @Override
    public void updateOnlineStatus(String userId, boolean online) {
        WorkerProfile profile = workerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Worker profile not found"));
        if (online && (profile.getWorkerStatus() == WorkerStatus.SUSPENDED
                || profile.getWorkerStatus() == WorkerStatus.PENDING_APPROVAL
                || profile.getWorkerStatus() == WorkerStatus.REJECTED)) {
            throw new DomainException("Cannot go online with status: " + profile.getWorkerStatus());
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
}
