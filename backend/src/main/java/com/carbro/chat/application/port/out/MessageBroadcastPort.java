package com.carbro.chat.application.port.out;

import com.carbro.chat.domain.model.ChatMessage;

public interface MessageBroadcastPort {
    void broadcastMessage(String chatId, ChatMessage message);
}
