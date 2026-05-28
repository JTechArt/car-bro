package com.carbro.payments.infrastructure.adapter.out.persistence;

import com.carbro.payments.application.port.out.PaymentMethodRepository;
import com.carbro.payments.domain.model.PaymentMethod;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MongoPaymentMethodRepository implements PaymentMethodRepository {

    private final MongoTemplate mongoTemplate;

    @Override
    public PaymentMethod save(PaymentMethod m) {
        return mongoTemplate.save(PaymentMethodDocument.fromDomain(m)).toDomain();
    }

    @Override
    public Optional<PaymentMethod> findById(String id) {
        return Optional.ofNullable(mongoTemplate.findById(id, PaymentMethodDocument.class))
                .map(PaymentMethodDocument::toDomain);
    }

    @Override
    public List<PaymentMethod> findByUserId(String userId) {
        return mongoTemplate.find(Query.query(Criteria.where("userId").is(userId)),
                PaymentMethodDocument.class).stream().map(PaymentMethodDocument::toDomain).toList();
    }

    @Override
    public void deleteById(String id) {
        mongoTemplate.remove(Query.query(Criteria.where("_id").is(id)), PaymentMethodDocument.class);
    }
}
