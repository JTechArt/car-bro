package com.carbro.chat.application.port.out;

import com.carbro.chat.domain.model.ChatMessage;
import java.util.List;

public interface MessageRepository {
    ChatMessage save(ChatMessage message);
    List<ChatMessage> findByChatIdOrderBySentAtAsc(String chatId);
}
