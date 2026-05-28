package com.carbro.chat.infrastructure.adapter.out.persistence;

import com.carbro.chat.domain.model.ChatMessage;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;

@Data @NoArgsConstructor @AllArgsConstructor
@Document(collection = "chat_messages")
public class MessageDocument {
    @Id private String id;
    @Indexed private String chatId;
    private String senderId;
    private String senderRole;
    private String senderDisplayName;
    private String body;
    private Instant sentAt;

    public static MessageDocument fromDomain(ChatMessage m) {
        return new MessageDocument(m.getId(), m.getChatId(), m.getSenderId(),
                m.getSenderRole(), m.getSenderDisplayName(), m.getBody(), m.getSentAt());
    }

    public ChatMessage toDomain() {
        return new ChatMessage(id, chatId, senderId, senderRole, senderDisplayName, body, sentAt);
    }
}
