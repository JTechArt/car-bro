package com.carbro.auth.infrastructure.adapter.out.persistence;

import com.carbro.auth.application.port.out.UserRepository;
import com.carbro.auth.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository @RequiredArgsConstructor
public class MongoUserRepository implements UserRepository {
    private final MongoTemplate mongoTemplate;

    @Override
    public User save(User user) {
        UserDocument doc = UserDocument.fromDomain(user);
        return mongoTemplate.save(doc).toDomain();
    }

    @Override
    public Optional<User> findById(String id) {
        return Optional.ofNullable(mongoTemplate.findById(id, UserDocument.class)).map(UserDocument::toDomain);
    }

    @Override
    public Optional<User> findByPhone(String phone) {
        Query query = Query.query(Criteria.where("phone").is(phone));
        return Optional.ofNullable(mongoTemplate.findOne(query, UserDocument.class)).map(UserDocument::toDomain);
    }
}
