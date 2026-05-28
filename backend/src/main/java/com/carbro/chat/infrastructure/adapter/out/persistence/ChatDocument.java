package com.carbro.chat.infrastructure.adapter.out.persistence;

import com.carbro.chat.domain.model.*;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor
@Document(collection = "chats")
public class ChatDocument {
    @Id private String id;
    private ChatType type;
    private List<String> participantIds;
    private String orderId;
    private ChatStatus status;
    private Instant createdAt;

    public static ChatDocument fromDomain(Chat c) {
        return new ChatDocument(c.getId(), c.getType(), c.getParticipantIds(),
                c.getOrderId(), c.getStatus(), c.getCreatedAt());
    }

    public Chat toDomain() {
        return new Chat(id, type, participantIds, orderId, status, createdAt);
    }
}
