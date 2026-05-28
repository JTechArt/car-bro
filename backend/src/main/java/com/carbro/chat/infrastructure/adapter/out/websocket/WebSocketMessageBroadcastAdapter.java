package com.carbro.chat.infrastructure.adapter.out.websocket;

import com.carbro.chat.application.port.out.MessageBroadcastPort;
import com.carbro.chat.domain.model.ChatMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import java.util.Map;

@Slf4j @Component @RequiredArgsConstructor
public class WebSocketMessageBroadcastAdapter implements MessageBroadcastPort {
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public void broadcastMessage(String chatId, ChatMessage message) {
        Map<String, Object> payload = Map.of(
                "chatId", chatId,
                "senderId", message.getSenderId(),
                "senderDisplayName", message.getSenderDisplayName(),
                "body", message.getBody(),
                "sentAt", message.getSentAt().toString()
        );
        messagingTemplate.convertAndSend("/topic/chat/" + chatId, payload);
        log.debug("Broadcast message in chat {} from {}", chatId, message.getSenderDisplayName());
    }
}
