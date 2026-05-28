package com.carbro.disputes.infrastructure.adapter.out.persistence;

import com.carbro.disputes.application.port.out.DisputeRepository;
import com.carbro.disputes.domain.model.Dispute;
import com.carbro.disputes.domain.model.DisputeStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MongoDisputeRepository implements DisputeRepository {

    private final MongoTemplate mongoTemplate;

    @Override
    public Dispute save(Dispute dispute) {
        return mongoTemplate.save(DisputeDocument.fromDomain(dispute)).toDomain();
    }

    @Override
    public Optional<Dispute> findById(String id) {
        return Optional.ofNullable(mongoTemplate.findById(id, DisputeDocument.class))
                .map(DisputeDocument::toDomain);
    }

    @Override
    public List<Dispute> findByStatus(DisputeStatus status) {
        Query q = Query.query(Criteria.where("status").is(status))
                .with(Sort.by(Sort.Direction.ASC, "createdAt"));
        return mongoTemplate.find(q, DisputeDocument.class).stream()
                .map(DisputeDocument::toDomain)
                .toList();
    }

    @Override
    public Optional<Dispute> findByOrderId(String orderId) {
        Query q = Query.query(Criteria.where("orderId").is(orderId));
        return Optional.ofNullable(mongoTemplate.findOne(q, DisputeDocument.class))
                .map(DisputeDocument::toDomain);
    }
}
