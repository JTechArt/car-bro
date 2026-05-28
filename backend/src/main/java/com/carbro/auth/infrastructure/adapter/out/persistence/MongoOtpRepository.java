package com.carbro.auth.infrastructure.adapter.out.persistence;

import com.carbro.auth.application.port.out.OtpRepository;
import com.carbro.auth.domain.model.OtpToken;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository @RequiredArgsConstructor
public class MongoOtpRepository implements OtpRepository {
    private final MongoTemplate mongoTemplate;

    @Override
    public OtpToken save(OtpToken otpToken) {
        Query query = Query.query(Criteria.where("phone").is(otpToken.getPhone()));
        Update update = new Update()
                .set("phone", otpToken.getPhone())
                .set("code", otpToken.getCode())
                .set("expiresAt", otpToken.getExpiresAt())
                .set("attempts", otpToken.getAttempts())
                .set("role", otpToken.getRole());
        OtpDocument result = mongoTemplate.findAndModify(
                query, update,
                FindAndModifyOptions.options().upsert(true).returnNew(true),
                OtpDocument.class);
        // findAndModify with upsert=true returns the document; result should not be null
        if (result == null) {
            // fallback: fetch the just-upserted document
            result = mongoTemplate.findOne(query, OtpDocument.class);
        }
        return result.toDomain();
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
