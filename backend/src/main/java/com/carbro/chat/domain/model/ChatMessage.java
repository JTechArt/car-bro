package com.carbro.chat.domain.model;

import lombok.*;
import java.time.Instant;

@Getter @AllArgsConstructor @With
public class ChatMessage {
    private final String id;
    private final String chatId;
    private final String senderId;
    private final String senderRole;          // CLIENT, WORKER, ADMIN
    private final String senderDisplayName;   // "Car-bro Support" for SUPPORT_CLIENT chats
    private final String body;
    private final Instant sentAt;
}
