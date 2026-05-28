package com.carbro.chat.application.port.in;

import com.carbro.chat.domain.model.*;
import java.util.List;

public interface GetOrCreateChatUseCase {
    Chat getOrCreateOrderChat(String orderId, List<String> participantIds);
    Chat getOrCreateSupportChat(String clientId);
    Chat getOrCreateAdminWorkerChat(String workerId);
}
