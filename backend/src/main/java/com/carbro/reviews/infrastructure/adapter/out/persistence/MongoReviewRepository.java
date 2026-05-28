package com.carbro.reviews.infrastructure.adapter.out.persistence;

import com.carbro.reviews.application.port.out.ReviewRepository;
import com.carbro.reviews.domain.model.Review;
import com.carbro.reviews.domain.model.ReviewDirection;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository @RequiredArgsConstructor
public class MongoReviewRepository implements ReviewRepository {

    private final MongoTemplate mongoTemplate;

    @Override
    public Review save(Review review) {
        try {
            return mongoTemplate.save(ReviewDocument.fromDomain(review)).toDomain();
        } catch (DuplicateKeyException e) {
            throw new com.carbro.shared.domain.exception.DomainException(
                    "Review already exists for this order and direction");
        }
    }

    @Override
    public Optional<Review> findByOrderIdAndDirection(String orderId, ReviewDirection direction) {
        Query q = Query.query(Criteria.where("orderId").is(orderId).and("direction").is(direction));
        return Optional.ofNullable(mongoTemplate.findOne(q, ReviewDocument.class)).map(ReviewDocument::toDomain);
    }

    @Override
    public List<Review> findByRevieweeIdAndDirection(String revieweeId, ReviewDirection direction) {
        Query q = Query.query(Criteria.where("revieweeId").is(revieweeId).and("direction").is(direction));
        return mongoTemplate.find(q, ReviewDocument.class).stream().map(ReviewDocument::toDomain).toList();
    }
}
