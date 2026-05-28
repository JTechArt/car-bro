package com.carbro.chat.application.port.out;

import com.carbro.chat.domain.model.*;
import java.util.List;
import java.util.Optional;

public interface ChatRepository {
    Chat save(Chat chat);
    Optional<Chat> findById(String id);
    Optional<Chat> findByOrderId(String orderId);
    Optional<Chat> findByTypeAndParticipant(ChatType type, String participantId);
    List<Chat> findByType(ChatType type);
}
