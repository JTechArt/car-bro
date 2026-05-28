package com.carbro.admin.infrastructure.adapter.out.persistence;

import com.carbro.admin.application.port.out.SystemConfigRepository;
import com.carbro.admin.domain.model.SystemConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository @RequiredArgsConstructor
public class MongoSystemConfigRepository implements SystemConfigRepository {

    private final MongoTemplate mongoTemplate;

    @Override
    public SystemConfig save(SystemConfig config) {
        Query q = Query.query(Criteria.where("key").is(config.key()));
        var existing = mongoTemplate.findOne(q, SystemConfigDocument.class);
        SystemConfigDocument doc = existing != null
                ? new SystemConfigDocument(existing.getId(), config.key(), config.value(), config.description())
                : SystemConfigDocument.fromDomain(config);
        return mongoTemplate.save(doc).toDomain();
    }

    @Override
    public Optional<SystemConfig> findByKey(String key) {
        Query q = Query.query(Criteria.where("key").is(key));
        return Optional.ofNullable(mongoTemplate.findOne(q, SystemConfigDocument.class))
                .map(SystemConfigDocument::toDomain);
    }

    @Override
    public List<SystemConfig> findAll() {
        return mongoTemplate.findAll(SystemConfigDocument.class).stream()
                .map(SystemConfigDocument::toDomain).toList();
    }
}
