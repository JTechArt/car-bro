package com.carbro.chat.infrastructure.adapter.in;

import com.carbro.chat.application.port.in.SendMessageUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;
import java.security.Principal;

@Slf4j @Controller @RequiredArgsConstructor
public class ChatWebSocketHandler {
    private final SendMessageUseCase sendMessageUseCase;

    public record SendMessagePayload(String body, String senderRole) {}

    @MessageMapping("/chat/{chatId}/send")
    public void handleMessage(@DestinationVariable String chatId,
                               @Payload SendMessagePayload payload, Principal principal) {
        if (principal == null) { log.warn("Unauthenticated chat message ignored"); return; }
        sendMessageUseCase.sendMessage(chatId, principal.getName(),
                payload.senderRole() != null ? payload.senderRole() : "CLIENT", payload.body());
    }
}
