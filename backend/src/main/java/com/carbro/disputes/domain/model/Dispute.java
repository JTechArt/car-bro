package com.carbro.disputes.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.With;

import java.time.Instant;
import java.util.List;

@Getter
@AllArgsConstructor
@With
public class Dispute {
    private final String id;
    private final String orderId;
    private final String clientId;
    private final String workerId;
    private final DisputeReason reason;
    private final String description;         // nullable
    private final List<String> evidenceUrls;  // S3 URLs, min 1 required
    private final DisputeStatus status;
    private final boolean strikeIssued;
    private final String adminNote;           // nullable, set on resolution
    private final Instant createdAt;
    private final Instant resolvedAt;         // nullable
}
