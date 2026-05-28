package com.carbro.admin.application.port.in;

import com.carbro.workers.domain.model.WorkerProfile;
import java.util.List;

public interface AdminWorkerUseCase {
    List<WorkerProfile> listWorkers(String statusFilter); // statusFilter can be null for all
    WorkerProfile approveWorker(String workerId);
    WorkerProfile rejectWorker(String workerId, String note);
    WorkerProfile suspendWorker(String workerId);
    WorkerProfile reactivateWorker(String workerId);
    WorkerProfile clearStrikes(String workerId);
}
