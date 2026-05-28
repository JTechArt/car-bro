package com.carbro.reviews.application.port.in;

import com.carbro.reviews.domain.model.Review;
import com.carbro.reviews.domain.model.ReviewDirection;

public interface SubmitReviewUseCase {
    Review submitReview(String orderId, String reviewerId, String revieweeId,
                        ReviewDirection direction, int rating, String comment);
}
