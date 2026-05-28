package com.carbro.chat.infrastructure.adapter.out.persistence;

import com.carbro.chat.application.port.out.ChatRepository;
import com.carbro.chat.domain.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository @RequiredArgsConstructor
public class MongoChatRepository implements ChatRepository {
    private final MongoTemplate mongoTemplate;

    @Override
    public Chat save(Chat chat) {
        return mongoTemplate.save(ChatDocument.fromDomain(chat)).toDomain();
    }

    @Override
    public Optional<Chat> findById(String id) {
        return Optional.ofNullable(mongoTemplate.findById(id, ChatDocument.class)).map(ChatDocument::toDomain);
    }

    @Override
    public Optional<Chat> findByOrderId(String orderId) {
        Query q = Query.query(Criteria.where("orderId").is(orderId));
        return Optional.ofNullable(mongoTemplate.findOne(q, ChatDocument.class)).map(ChatDocument::toDomain);
    }

    @Override
    public Optional<Chat> findByTypeAndParticipant(ChatType type, String participantId) {
        Query q = Query.query(Criteria.where("type").is(type).and("participantIds").in(participantId));
        return Optional.ofNullable(mongoTemplate.findOne(q, ChatDocument.class)).map(ChatDocument::toDomain);
    }

    @Override
    public List<Chat> findByType(ChatType type) {
        Query q = Query.query(Criteria.where("type").is(type));
        return mongoTemplate.find(q, ChatDocument.class).stream().map(ChatDocument::toDomain).toList();
    }
}
