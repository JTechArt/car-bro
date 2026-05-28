package com.carbro.disputes.application.port.in;

import com.carbro.disputes.domain.model.Dispute;
import com.carbro.disputes.domain.model.DisputeReason;

import java.util.List;

public interface OpenDisputeUseCase {
    Dispute openDispute(String orderId, String clientId, String workerId,
                        DisputeReason reason, String description, List<String> evidenceUrls);
}
