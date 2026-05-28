package com.carbro.admin.infrastructure.adapter.out.persistence;

import com.carbro.admin.application.port.out.PromoRepository;
import com.carbro.admin.domain.model.Promo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository @RequiredArgsConstructor
public class MongoPromoRepository implements PromoRepository {

    private final MongoTemplate mongoTemplate;

    @Override
    public Promo save(Promo promo) {
        return mongoTemplate.save(PromoDocument.fromDomain(promo)).toDomain();
    }

    @Override
    public Optional<Promo> findById(String id) {
        return Optional.ofNullable(mongoTemplate.findById(id, PromoDocument.class))
                .map(PromoDocument::toDomain);
    }

    @Override
    public Optional<Promo> findByCode(String code) {
        Query q = Query.query(Criteria.where("code").is(code));
        return Optional.ofNullable(mongoTemplate.findOne(q, PromoDocument.class))
                .map(PromoDocument::toDomain);
    }

    @Override
    public List<Promo> findAll() {
        return mongoTemplate.findAll(PromoDocument.class).stream()
                .map(PromoDocument::toDomain).toList();
    }
}
