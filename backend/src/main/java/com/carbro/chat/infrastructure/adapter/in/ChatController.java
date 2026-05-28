package com.carbro.chat.infrastructure.adapter.in;

import com.carbro.chat.application.port.in.*;
import com.carbro.chat.domain.model.*;
import com.carbro.shared.infrastructure.web.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequiredArgsConstructor
public class ChatController {

    private final GetOrCreateChatUseCase getOrCreateChatUseCase;
    private final SendMessageUseCase sendMessageUseCase;
    private final GetChatHistoryUseCase getChatHistoryUseCase;

    public record SendMessageRequest(@NotBlank String body, @NotBlank String senderRole) {}

    // Order chat endpoints
    @GetMapping("/api/chats/order/{orderId}")
    public ResponseEntity<ApiResponse<Chat>> getOrderChat(@PathVariable String orderId, Authentication auth) {
        Chat chat = getOrCreateChatUseCase.getOrCreateOrderChat(orderId, List.of(auth.getName()));
        return ResponseEntity.ok(ApiResponse.ok(chat));
    }

    @PostMapping("/api/chats/order/{orderId}/messages")
    public ResponseEntity<ApiResponse<ChatMessage>> sendOrderMessage(
            @PathVariable String orderId, @Valid @RequestBody SendMessageRequest req, Authentication auth) {
        Chat chat = getOrCreateChatUseCase.getOrCreateOrderChat(orderId, List.of(auth.getName()));
        ChatMessage msg = sendMessageUseCase.sendMessage(chat.getId(), auth.getName(), req.senderRole(), req.body());
        return ResponseEntity.ok(ApiResponse.ok(msg));
    }

    @GetMapping("/api/chats/{chatId}/messages")
    public ResponseEntity<ApiResponse<List<ChatMessage>>> getChatMessages(@PathVariable String chatId) {
        return ResponseEntity.ok(ApiResponse.ok(getChatHistoryUseCase.getChatHistory(chatId)));
    }

    // Support chat endpoints
    @GetMapping("/api/chats/support")
    public ResponseEntity<ApiResponse<Chat>> getSupportChat(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(getOrCreateChatUseCase.getOrCreateSupportChat(auth.getName())));
    }

    @PostMapping("/api/chats/support/messages")
    public ResponseEntity<ApiResponse<ChatMessage>> sendSupportMessage(
            @Valid @RequestBody SendMessageRequest req, Authentication auth) {
        Chat chat = getOrCreateChatUseCase.getOrCreateSupportChat(auth.getName());
        return ResponseEntity.ok(ApiResponse.ok(
                sendMessageUseCase.sendMessage(chat.getId(), auth.getName(), req.senderRole(), req.body())));
    }
}
