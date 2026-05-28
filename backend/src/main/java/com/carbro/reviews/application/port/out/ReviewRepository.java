package com.carbro.reviews.application.port.out;

import com.carbro.reviews.domain.model.Review;
import com.carbro.reviews.domain.model.ReviewDirection;
import java.util.List;
import java.util.Optional;

public interface ReviewRepository {
    Review save(Review review);
    Optional<Review> findByOrderIdAndDirection(String orderId, ReviewDirection direction);
    List<Review> findByRevieweeIdAndDirection(String revieweeId, ReviewDirection direction);
}
