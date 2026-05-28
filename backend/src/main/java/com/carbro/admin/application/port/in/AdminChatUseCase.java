package com.carbro.admin.application.port.in;

import com.carbro.chat.domain.model.Chat;
import java.util.List;

public interface AdminChatUseCase {
    List<Chat> getSupportConversations();
    List<Chat> getWorkerConversations();
}
