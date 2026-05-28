package com.carbro.reviews.application.service;

import com.carbro.reviews.application.port.in.*;
import com.carbro.reviews.application.port.out.*;
import com.carbro.reviews.domain.model.*;
import com.carbro.shared.domain.exception.DomainException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.List;

@Slf4j
@Service
public class ReviewService implements SubmitReviewUseCase, GetReviewsUseCase {

    private final ReviewRepository reviewRepository;
    private final RatingUpdatePort workerRatingPort;
    private final RatingUpdatePort clientRatingPort;

    public ReviewService(ReviewRepository reviewRepository,
                         @Qualifier("workerRatingUpdateAdapter") RatingUpdatePort workerRatingPort,
                         @Qualifier("clientRatingUpdateAdapter") RatingUpdatePort clientRatingPort) {
        this.reviewRepository = reviewRepository;
        this.workerRatingPort = workerRatingPort;
        this.clientRatingPort = clientRatingPort;
    }

    @Override
    public Review submitReview(String orderId, String reviewerId, String revieweeId,
                               ReviewDirection direction, int rating, String comment) {
        if (rating < 1 || rating > 5) {
            throw new DomainException("Rating must be between 1 and 5");
        }
        reviewRepository.findByOrderIdAndDirection(orderId, direction).ifPresent(existing -> {
            throw new DomainException("Already reviewed this order in direction: " + direction);
        });

        Review review = new Review(null, orderId, reviewerId, revieweeId,
                direction, rating, comment, Instant.now());
        Review saved = reviewRepository.save(review);

        updateRatingAverage(revieweeId, direction);
        return saved;
    }

    @Override
    public List<Review> getWorkerReviews(String workerId) {
        return reviewRepository.findByRevieweeIdAndDirection(workerId, ReviewDirection.CLIENT_TO_WORKER);
    }

    @Override
    public List<Review> getClientReviews(String clientId) {
        return reviewRepository.findByRevieweeIdAndDirection(clientId, ReviewDirection.WORKER_TO_CLIENT);
    }

    private void updateRatingAverage(String revieweeId, ReviewDirection direction) {
        List<Review> reviews = reviewRepository.findByRevieweeIdAndDirection(revieweeId, direction);
        double avg = reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
        int count = reviews.size();

        RatingUpdatePort port = (direction == ReviewDirection.CLIENT_TO_WORKER)
                ? workerRatingPort : clientRatingPort;
        port.updateRating(revieweeId, avg, count);
    }
}
