package com.carbro.reviews.application.port.in;

import com.carbro.reviews.domain.model.Review;
import java.util.List;

public interface GetReviewsUseCase {
    List<Review> getWorkerReviews(String workerId);
    List<Review> getClientReviews(String clientId);
}
