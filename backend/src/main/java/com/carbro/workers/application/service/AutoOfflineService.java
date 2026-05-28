package com.carbro.workers.application.service;

import com.carbro.shared.domain.exception.DomainException;
import com.carbro.shared.domain.exception.NotFoundException;
import com.carbro.workers.application.port.in.ReactivateWorkerUseCase;
import com.carbro.workers.application.port.out.WorkerProfileRepository;
import com.carbro.workers.domain.model.OnlineStatus;
import com.carbro.workers.domain.model.WorkerProfile;
import com.carbro.workers.domain.model.WorkerStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AutoOfflineService implements ReactivateWorkerUseCase {

    private final WorkerProfileRepository workerProfileRepository;
    private final int autoOfflineThreshold;

    public AutoOfflineService(WorkerProfileRepository workerProfileRepository,
                              @Value("${carbro.auto-offline-threshold:2}") int autoOfflineThreshold) {
        this.workerProfileRepository = workerProfileRepository;
        this.autoOfflineThreshold = autoOfflineThreshold;
    }

    public void incrementMissedCount(String workerProfileId) {
        WorkerProfile profile = workerProfileRepository.findById(workerProfileId)
                .orElseThrow(() -> new NotFoundException("Worker profile not found: " + workerProfileId));
        int newCount = profile.getMissedRequestCount() + 1;
        WorkerProfile updated = profile.withMissedRequestCount(newCount);
        if (newCount >= autoOfflineThreshold) {
            updated = updated.withOnlineStatus(OnlineStatus.AUTO_OFFLINED);
            log.info("Worker {} auto-offlined after {} missed requests", workerProfileId, newCount);
        }
        workerProfileRepository.save(updated);
    }

    @Override
    public void reactivate(String userId) {
        WorkerProfile profile = workerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Worker profile not found for user: " + userId));

        if (profile.getWorkerStatus() == WorkerStatus.SUSPENDED
                || profile.getWorkerStatus() == WorkerStatus.REJECTED) {
            throw new DomainException("Cannot reactivate: account is " + profile.getWorkerStatus());
        }

        workerProfileRepository.save(profile.withMissedRequestCount(0).withOnlineStatus(OnlineStatus.ONLINE));
        log.info("Worker {} reactivated by user {}", profile.getId(), userId);
    }
}
