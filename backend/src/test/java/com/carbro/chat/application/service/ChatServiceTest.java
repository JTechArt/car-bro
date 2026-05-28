package com.carbro.chat.application.service;

import com.carbro.chat.application.port.out.*;
import com.carbro.chat.domain.model.*;
import com.carbro.shared.domain.exception.DomainException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock private ChatRepository chatRepository;
    @Mock private MessageRepository messageRepository;
    @Mock private MessageBroadcastPort messageBroadcastPort;
    private ChatService chatService;

    @BeforeEach void setUp() {
        chatService = new ChatService(chatRepository, messageRepository, messageBroadcastPort);
    }

    @Test
    void sendMessage_onOpenChat_savesAndBroadcasts() {
        Chat chat = new Chat("chat-1", ChatType.ORDER, List.of("c1", "w1"), "ord-1", ChatStatus.OPEN, Instant.now());
        when(chatRepository.findById("chat-1")).thenReturn(Optional.of(chat));
        when(messageRepository.save(any())).thenAnswer(inv -> {
            ChatMessage m = inv.getArgument(0);
            return new ChatMessage("msg-1", m.getChatId(), m.getSenderId(), m.getSenderRole(),
                    m.getSenderDisplayName(), m.getBody(), m.getSentAt());
        });

        ChatMessage result = chatService.sendMessage("chat-1", "client-1", "CLIENT", "Hello!");

        assertThat(result.getBody()).isEqualTo("Hello!");
        assertThat(result.getSenderDisplayName()).isEqualTo("client-1");
        verify(messageBroadcastPort).broadcastMessage(eq("chat-1"), any());
    }

    @Test
    void sendMessage_onArchivedChat_throwsDomainException() {
        Chat archived = new Chat("chat-1", ChatType.ORDER, List.of(), "ord-1", ChatStatus.ARCHIVED, Instant.now());
        when(chatRepository.findById("chat-1")).thenReturn(Optional.of(archived));

        assertThatThrownBy(() -> chatService.sendMessage("chat-1", "c1", "CLIENT", "Hi"))
                .isInstanceOf(DomainException.class).hasMessageContaining("closed");
    }

    @Test
    void sendMessage_onSupportChat_setsDisplayNameToCarBroSupport() {
        Chat support = new Chat("chat-1", ChatType.SUPPORT_CLIENT, List.of("client-1"), null, ChatStatus.OPEN, Instant.now());
        when(chatRepository.findById("chat-1")).thenReturn(Optional.of(support));
        when(messageRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ChatMessage result = chatService.sendMessage("chat-1", "admin-1", "ADMIN", "How can we help?");

        assertThat(result.getSenderDisplayName()).isEqualTo("Car-bro Support");
    }

    @Test
    void getOrCreateOrderChat_whenExists_returnsExisting() {
        Chat existing = new Chat("chat-1", ChatType.ORDER, List.of("c1", "w1"), "ord-1", ChatStatus.OPEN, Instant.now());
        when(chatRepository.findByOrderId("ord-1")).thenReturn(Optional.of(existing));

        Chat result = chatService.getOrCreateOrderChat("ord-1", List.of("c1", "w1"));

        assertThat(result.getId()).isEqualTo("chat-1");
        verify(chatRepository, never()).save(any());
    }

    @Test
    void archiveChat_setsStatusToArchived() {
        Chat chat = new Chat("chat-1", ChatType.ORDER, List.of(), "ord-1", ChatStatus.OPEN, Instant.now());
        when(chatRepository.findByOrderId("ord-1")).thenReturn(Optional.of(chat));
        when(chatRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        chatService.archiveChatByOrderId("ord-1");

        verify(chatRepository).save(argThat(c -> c.getStatus() == ChatStatus.ARCHIVED));
    }
}
