package com.carbro.disputes.application.port.in;

import com.carbro.disputes.domain.model.Dispute;

import java.util.List;
import java.util.Optional;

public interface GetDisputesUseCase {
    List<Dispute> getOpenDisputes();
    Optional<Dispute> findById(String id);
}
