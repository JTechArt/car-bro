package com.carbro.chat.domain.model;

import lombok.*;
import java.time.Instant;
import java.util.List;

@Getter @AllArgsConstructor @With
public class Chat {
    private final String id;
    private final ChatType type;
    private final List<String> participantIds;
    private final String orderId;        // nullable, set for ORDER type
    private final ChatStatus status;
    private final Instant createdAt;
}
