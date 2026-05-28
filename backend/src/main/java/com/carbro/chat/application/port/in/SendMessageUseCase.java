package com.carbro.chat.application.port.in;

import com.carbro.chat.domain.model.ChatMessage;

public interface SendMessageUseCase {
    ChatMessage sendMessage(String chatId, String senderId, String senderRole, String body);
}
