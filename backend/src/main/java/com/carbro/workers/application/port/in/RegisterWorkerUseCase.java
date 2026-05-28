package com.carbro.workers.application.port.in;

import com.carbro.workers.domain.model.WorkerProfile;

public interface RegisterWorkerUseCase {
    WorkerProfile registerWorker(String userId, String name, String phone, String idPhotoUrl);
}
