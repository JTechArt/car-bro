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

    public record SendMessagePayload(String body) {}

    @MessageMapping("/chat/{chatId}/send")
    public void handleMessage(@DestinationVariable String chatId,
                               @Payload SendMessagePayload payload, Principal principal) {
        if (principal == null) { log.warn("Unauthenticated chat message ignored"); return; }
        String senderRole = "CLIENT";
        if (principal instanceof org.springframework.security.authentication.UsernamePasswordAuthenticationToken token) {
            senderRole = token.getAuthorities().stream()
                    .map(a -> a.getAuthority())
                    .filter(a -> a.startsWith("ROLE_"))
                    .map(a -> a.substring(5))
                    .findFirst().orElse("CLIENT");
        }
        sendMessageUseCase.sendMessage(chatId, principal.getName(), senderRole, payload.body());
    }
}
