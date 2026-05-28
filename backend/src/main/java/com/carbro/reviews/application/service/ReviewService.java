package com.carbro.reviews.application.service;

import com.carbro.auth.application.port.out.UserRepository;
import com.carbro.reviews.application.port.in.GetReviewsUseCase;
import com.carbro.reviews.application.port.in.SubmitReviewUseCase;
import com.carbro.reviews.application.port.out.ReviewRepository;
import com.carbro.reviews.domain.model.Review;
import com.carbro.reviews.domain.model.ReviewDirection;
import com.carbro.shared.domain.exception.DomainException;
import com.carbro.workers.application.port.out.WorkerProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.List;

@Slf4j @Service @RequiredArgsConstructor
public class ReviewService implements SubmitReviewUseCase, GetReviewsUseCase {

    private final ReviewRepository reviewRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final UserRepository userRepository;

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
        if (direction == ReviewDirection.CLIENT_TO_WORKER) {
            List<Review> reviews = reviewRepository.findByRevieweeIdAndDirection(revieweeId, direction);
            double avg = reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
            workerProfileRepository.findById(revieweeId).ifPresent(worker ->
                    workerProfileRepository.save(worker.withRatingAverage(avg).withRatingCount(reviews.size())));
        } else {
            List<Review> reviews = reviewRepository.findByRevieweeIdAndDirection(revieweeId, direction);
            double avg = reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
            userRepository.findById(revieweeId).ifPresent(user ->
                    userRepository.save(user.withRatingAverage(avg).withRatingCount(reviews.size())));
        }
    }
}
