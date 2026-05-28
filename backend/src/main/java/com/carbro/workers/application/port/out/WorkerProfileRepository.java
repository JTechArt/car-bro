package com.carbro.workers.application.port.out;

import com.carbro.workers.domain.model.WorkerProfile;

import java.util.List;
import java.util.Optional;

public interface WorkerProfileRepository {
    WorkerProfile save(WorkerProfile profile);
    Optional<WorkerProfile> findById(String id);
    Optional<WorkerProfile> findByUserId(String userId);
    List<WorkerProfile> findAll();
}
