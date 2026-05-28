package com.carbro.orders.infrastructure.adapter.out.persistence;

import com.carbro.orders.application.port.out.OrderRepository;
import com.carbro.orders.domain.model.Order;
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
public class MongoOrderRepository implements OrderRepository {

    private final MongoTemplate mongoTemplate;

    @Override
    public Order save(Order order) {
        return mongoTemplate.save(OrderDocument.fromDomain(order)).toDomain();
    }

    @Override
    public Optional<Order> findById(String id) {
        return Optional.ofNullable(mongoTemplate.findById(id, OrderDocument.class))
                .map(OrderDocument::toDomain);
    }

    @Override
    public List<Order> findByClientId(String clientId) {
        Query q = Query.query(Criteria.where("clientId").is(clientId))
                .with(Sort.by(Sort.Direction.DESC, "createdAt"));
        return mongoTemplate.find(q, OrderDocument.class).stream()
                .map(OrderDocument::toDomain).toList();
    }

    @Override
    public List<Order> findByWorkerId(String workerId) {
        Query q = Query.query(Criteria.where("workerId").is(workerId))
                .with(Sort.by(Sort.Direction.DESC, "createdAt"));
        return mongoTemplate.find(q, OrderDocument.class).stream()
                .map(OrderDocument::toDomain).toList();
    }
}
