package com.carbro.chat.application.port.in;

import com.carbro.chat.domain.model.ChatMessage;
import java.util.List;

public interface GetChatHistoryUseCase {
    List<ChatMessage> getChatHistory(String chatId);
}
