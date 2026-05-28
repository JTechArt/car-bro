package com.carbro.notifications.domain.model;

import lombok.*;
import java.time.Instant;

@Getter @AllArgsConstructor @With
public class Notification {
    private final String id;
    private final String userId;
    private final String title;
    private final String body;
    private final NotificationType type;
    private final String referenceId;   // orderId, disputeId, etc. — nullable
    private final boolean read;
    private final Instant createdAt;
}
