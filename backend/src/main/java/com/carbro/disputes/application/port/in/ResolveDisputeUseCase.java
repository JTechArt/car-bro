package com.carbro.disputes.application.port.in;

import com.carbro.disputes.domain.model.Dispute;
import com.carbro.disputes.domain.model.DisputeStatus;

public interface ResolveDisputeUseCase {
    Dispute resolveDispute(String disputeId, DisputeStatus resolution, String adminNote);
}
