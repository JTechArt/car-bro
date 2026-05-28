package com.carbro.admin.application.service;

import com.carbro.admin.application.port.in.AdminChatUseCase;
import com.carbro.chat.application.port.out.ChatRepository;
import com.carbro.chat.domain.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service @RequiredArgsConstructor
public class AdminChatService implements AdminChatUseCase {

    private final ChatRepository chatRepository;

    @Override
    public List<Chat> getSupportConversations() {
        return chatRepository.findByType(ChatType.SUPPORT_CLIENT);
    }

    @Override
    public List<Chat> getWorkerConversations() {
        return chatRepository.findByType(ChatType.ADMIN_WORKER);
    }
}
