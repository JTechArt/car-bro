package com.carbro.reviews.infrastructure.adapter.out.persistence;

import com.carbro.reviews.domain.model.Review;
import com.carbro.reviews.domain.model.ReviewDirection;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;

@Data @NoArgsConstructor @AllArgsConstructor
@Document(collection = "reviews")
@CompoundIndex(name = "order_direction_unique", def = "{'orderId': 1, 'direction': 1}", unique = true)
public class ReviewDocument {
    @Id private String id;
    private String orderId;
    private String reviewerId;
    private String revieweeId;
    private ReviewDirection direction;
    private int rating;
    private String comment;
    private Instant createdAt;

    public static ReviewDocument fromDomain(Review r) {
        return new ReviewDocument(r.getId(), r.getOrderId(), r.getReviewerId(),
                r.getRevieweeId(), r.getDirection(), r.getRating(), r.getComment(), r.getCreatedAt());
    }

    public Review toDomain() {
        return new Review(id, orderId, reviewerId, revieweeId, direction, rating, comment, createdAt);
    }
}
