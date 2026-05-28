package com.carbro.admin.infrastructure.adapter.out.persistence;

import com.carbro.admin.application.port.out.PromoRepository;
import com.carbro.admin.domain.model.Promo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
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

    @Override
    public Optional<Promo> incrementUsedCountIfValid(String promoId) {
        Query findAndIncrementQuery = Query.query(
                Criteria.where("_id").is(promoId).and("active").is(true));
        Update update = new Update().inc("usedCount", 1);
        PromoDocument updated = mongoTemplate.findAndModify(
                findAndIncrementQuery, update,
                FindAndModifyOptions.options().returnNew(true),
                PromoDocument.class);
        if (updated == null) return Optional.empty();
        // If we over-incremented (usedCount now > maxUses and maxUses > 0), undo
        if (updated.getMaxUses() > 0 && updated.getUsedCount() > updated.getMaxUses()) {
            mongoTemplate.findAndModify(
                    Query.query(Criteria.where("_id").is(promoId)),
                    new Update().inc("usedCount", -1),
                    PromoDocument.class);
            return Optional.empty();
        }
        return Optional.of(updated.toDomain());
    }
}
