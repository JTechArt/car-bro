package com.carbro.auth.infrastructure.adapter.out.persistence;

import com.carbro.auth.application.port.out.OtpRepository;
import com.carbro.auth.domain.model.OtpToken;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository @RequiredArgsConstructor
public class MongoOtpRepository implements OtpRepository {
    private final MongoTemplate mongoTemplate;

    @Override
    public OtpToken save(OtpToken otpToken) {
        // Remove any existing OTP for this phone before saving (upsert-like)
        Query existing = Query.query(Criteria.where("phone").is(otpToken.getPhone()));
        mongoTemplate.remove(existing, OtpDocument.class);
        return mongoTemplate.save(OtpDocument.fromDomain(otpToken)).toDomain();
    }

    @Override
    public Optional<OtpToken> findByPhone(String phone) {
        Query query = Query.query(Criteria.where("phone").is(phone));
        return Optional.ofNullable(mongoTemplate.findOne(query, OtpDocument.class)).map(OtpDocument::toDomain);
    }

    @Override
    public void delete(OtpToken otpToken) {
        Query query = Query.query(Criteria.where("phone").is(otpToken.getPhone()));
        mongoTemplate.remove(query, OtpDocument.class);
    }
}
