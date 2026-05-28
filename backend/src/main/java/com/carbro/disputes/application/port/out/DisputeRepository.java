package com.carbro.disputes.application.port.out;

import com.carbro.disputes.domain.model.Dispute;
import com.carbro.disputes.domain.model.DisputeStatus;

import java.util.List;
import java.util.Optional;

public interface DisputeRepository {
    Dispute save(Dispute dispute);
    Optional<Dispute> findById(String id);
    List<Dispute> findByStatus(DisputeStatus status);
    Optional<Dispute> findByOrderId(String orderId);
}
