package com.carbro.chat.application.service;

import com.carbro.chat.application.port.in.*;
import com.carbro.chat.application.port.out.*;
import com.carbro.chat.domain.model.*;
import com.carbro.shared.domain.exception.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.List;

@Slf4j @Service @RequiredArgsConstructor
public class ChatService implements SendMessageUseCase, GetChatHistoryUseCase,
        GetOrCreateChatUseCase, ArchiveChatUseCase {

    private final ChatRepository chatRepository;
    private final MessageRepository messageRepository;
    private final MessageBroadcastPort messageBroadcastPort;

    @Override
    public ChatMessage sendMessage(String chatId, String senderId, String senderRole, String body) {
        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new NotFoundException("Chat not found: " + chatId));
        if (chat.getStatus() == ChatStatus.ARCHIVED) {
            throw new DomainException("Chat is closed and no longer accepts messages");
        }
        String displayName = (chat.getType() == ChatType.SUPPORT_CLIENT && "ADMIN".equals(senderRole))
                ? "Car-bro Support" : senderId;
        ChatMessage message = new ChatMessage(null, chatId, senderId, senderRole, displayName, body, Instant.now());
        ChatMessage saved = messageRepository.save(message);
        messageBroadcastPort.broadcastMessage(chatId, saved);
        return saved;
    }

    @Override
    public List<ChatMessage> getChatHistory(String chatId) {
        return messageRepository.findByChatIdOrderBySentAtAsc(chatId);
    }

    @Override
    public Chat getOrCreateOrderChat(String orderId, List<String> participantIds) {
        return chatRepository.findByOrderId(orderId).orElseGet(() ->
                chatRepository.save(new Chat(null, ChatType.ORDER, participantIds, orderId,
                        ChatStatus.OPEN, Instant.now())));
    }

    @Override
    public Chat getOrCreateSupportChat(String clientId) {
        return chatRepository.findByTypeAndParticipant(ChatType.SUPPORT_CLIENT, clientId)
                .orElseGet(() -> chatRepository.save(new Chat(null, ChatType.SUPPORT_CLIENT,
                        List.of(clientId), null, ChatStatus.OPEN, Instant.now())));
    }

    @Override
    public Chat getOrCreateAdminWorkerChat(String workerId) {
        return chatRepository.findByTypeAndParticipant(ChatType.ADMIN_WORKER, workerId)
                .orElseGet(() -> chatRepository.save(new Chat(null, ChatType.ADMIN_WORKER,
                        List.of(workerId), null, ChatStatus.OPEN, Instant.now())));
    }

    @Override
    public void archiveChatByOrderId(String orderId) {
        chatRepository.findByOrderId(orderId).ifPresent(chat -> {
            chatRepository.save(chat.withStatus(ChatStatus.ARCHIVED));
            log.info("Archived chat for order {}", orderId);
        });
    }
}
