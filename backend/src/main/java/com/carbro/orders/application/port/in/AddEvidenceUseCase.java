package com.carbro.orders.application.port.in;

import com.carbro.orders.domain.model.Order;

public interface AddEvidenceUseCase {
    Order addEvidence(String orderId, String evidenceUrl);
}
