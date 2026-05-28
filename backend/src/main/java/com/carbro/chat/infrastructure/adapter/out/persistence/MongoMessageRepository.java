package com.carbro.chat.infrastructure.adapter.out.persistence;

import com.carbro.chat.application.port.out.MessageRepository;
import com.carbro.chat.domain.model.ChatMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository @RequiredArgsConstructor
public class MongoMessageRepository implements MessageRepository {
    private final MongoTemplate mongoTemplate;

    @Override
    public ChatMessage save(ChatMessage message) {
        return mongoTemplate.save(MessageDocument.fromDomain(message)).toDomain();
    }

    @Override
    public List<ChatMessage> findByChatIdOrderBySentAtAsc(String chatId) {
        Query q = Query.query(Criteria.where("chatId").is(chatId))
                .with(Sort.by(Sort.Direction.ASC, "sentAt"));
        return mongoTemplate.find(q, MessageDocument.class).stream()
                .map(MessageDocument::toDomain).toList();
    }
}
