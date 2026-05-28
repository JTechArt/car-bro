package com.carbro.notifications.infrastructure.adapter.out.persistence;

import com.carbro.notifications.application.port.out.NotificationRepository;
import com.carbro.notifications.domain.model.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository @RequiredArgsConstructor
public class MongoNotificationRepository implements NotificationRepository {

    private final MongoTemplate mongoTemplate;

    @Override
    public Notification save(Notification notification) {
        return mongoTemplate.save(NotificationDocument.fromDomain(notification)).toDomain();
    }

    @Override
    public Optional<Notification> findById(String id) {
        return Optional.ofNullable(mongoTemplate.findById(id, NotificationDocument.class))
                .map(NotificationDocument::toDomain);
    }

    @Override
    public List<Notification> findByUserId(String userId) {
        Query q = Query.query(Criteria.where("userId").is(userId))
                .with(Sort.by(Sort.Direction.DESC, "createdAt"));
        return mongoTemplate.find(q, NotificationDocument.class).stream()
                .map(NotificationDocument::toDomain).toList();
    }

    @Override
    public void markAllReadByUserId(String userId) {
        Query q = Query.query(Criteria.where("userId").is(userId).and("read").is(false));
        mongoTemplate.updateMulti(q,
                new org.springframework.data.mongodb.core.query.Update().set("read", true),
                NotificationDocument.class);
    }
}
