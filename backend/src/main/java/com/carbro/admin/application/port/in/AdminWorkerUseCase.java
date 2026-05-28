package com.carbro.admin.application.port.in;

import com.carbro.workers.domain.model.WorkerProfile;

public interface AdminWorkerUseCase {
    WorkerProfile approveWorker(String workerId);
    WorkerProfile rejectWorker(String workerId, String note);
    WorkerProfile suspendWorker(String workerId);
    WorkerProfile reactivateWorker(String workerId);
    WorkerProfile clearStrikes(String workerId);
}
