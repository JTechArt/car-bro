package com.carbro.admin.application.service;

import com.carbro.admin.application.port.in.AdminWorkerUseCase;
import com.carbro.notifications.application.port.in.SendNotificationUseCase;
import com.carbro.notifications.domain.model.NotificationType;
import com.carbro.shared.domain.exception.NotFoundException;
import com.carbro.workers.application.port.out.WorkerProfileRepository;
import com.carbro.workers.domain.model.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

@Slf4j @Service @RequiredArgsConstructor
public class AdminWorkerService implements AdminWorkerUseCase {

    private final WorkerProfileRepository workerProfileRepository;
    private final SendNotificationUseCase sendNotificationUseCase;

    @Override
    public List<WorkerProfile> listWorkers(String statusFilter) {
        List<WorkerProfile> all = workerProfileRepository.findAll();
        if (statusFilter == null || statusFilter.isBlank()) return all;
        try {
            WorkerStatus ws = WorkerStatus.valueOf(statusFilter.toUpperCase());
            return all.stream().filter(w -> w.getWorkerStatus() == ws).toList();
        } catch (IllegalArgumentException e) {
            return all; // unknown status filter — return all
        }
    }

    @Override
    public WorkerProfile approveWorker(String workerId) {
        WorkerProfile w = getWorker(workerId);
        WorkerProfile updated = workerProfileRepository.save(w.withWorkerStatus(WorkerStatus.ACTIVE));
        sendNotificationUseCase.sendNotification(w.getUserId(), NotificationType.WORKER_APPROVED,
                "Application Approved", "Welcome to Car-bro! You can now go online.", workerId);
        return updated;
    }

    @Override
    public WorkerProfile rejectWorker(String workerId, String note) {
        WorkerProfile w = getWorker(workerId);
        WorkerProfile updated = workerProfileRepository.save(w.withWorkerStatus(WorkerStatus.REJECTED));
        sendNotificationUseCase.sendNotification(w.getUserId(), NotificationType.WORKER_REJECTED,
                "Application Update", "Your application was not approved at this time.", workerId);
        return updated;
    }

    @Override
    public WorkerProfile suspendWorker(String workerId) {
        WorkerProfile w = getWorker(workerId);
        WorkerProfile updated = workerProfileRepository.save(
                w.withWorkerStatus(WorkerStatus.SUSPENDED).withOnlineStatus(OnlineStatus.OFFLINE));
        sendNotificationUseCase.sendNotification(w.getUserId(), NotificationType.WORKER_SUSPENDED,
                "Account Suspended", "Your account has been suspended. Contact support.", workerId);
        return updated;
    }

    @Override
    public WorkerProfile reactivateWorker(String workerId) {
        WorkerProfile w = getWorker(workerId);
        return workerProfileRepository.save(w.withWorkerStatus(WorkerStatus.ACTIVE));
    }

    @Override
    public WorkerProfile clearStrikes(String workerId) {
        WorkerProfile w = getWorker(workerId);
        return workerProfileRepository.save(w.withStrikeCount(0));
    }

    private WorkerProfile getWorker(String workerId) {
        return workerProfileRepository.findById(workerId)
                .orElseThrow(() -> new NotFoundException("Worker not found: " + workerId));
    }
}
