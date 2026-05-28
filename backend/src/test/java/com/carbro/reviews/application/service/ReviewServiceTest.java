package com.carbro.reviews.application.service;

import com.carbro.reviews.application.port.out.RatingUpdatePort;
import com.carbro.reviews.application.port.out.ReviewRepository;
import com.carbro.reviews.domain.model.*;
import com.carbro.shared.domain.exception.DomainException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock private ReviewRepository reviewRepository;
    @Mock private RatingUpdatePort workerRatingPort;
    @Mock private RatingUpdatePort clientRatingPort;
    private ReviewService reviewService;

    @BeforeEach
    void setUp() {
        reviewService = new ReviewService(reviewRepository, workerRatingPort, clientRatingPort);
    }

    @Test
    void submitReview_withValidRating_shouldSaveAndUpdateWorkerRating() {
        when(reviewRepository.findByOrderIdAndDirection("ord-1", ReviewDirection.CLIENT_TO_WORKER))
                .thenReturn(Optional.empty());
        when(reviewRepository.save(any())).thenAnswer(inv -> {
            Review r = inv.getArgument(0);
            return new Review("rev-1", r.getOrderId(), r.getReviewerId(), r.getRevieweeId(),
                    r.getDirection(), r.getRating(), r.getComment(), Instant.now());
        });
        when(reviewRepository.findByRevieweeIdAndDirection("worker-1", ReviewDirection.CLIENT_TO_WORKER))
                .thenReturn(List.of(new Review("rev-1", "ord-1", "client-1", "worker-1",
                        ReviewDirection.CLIENT_TO_WORKER, 5, null, Instant.now())));

        Review result = reviewService.submitReview("ord-1", "client-1", "worker-1",
                ReviewDirection.CLIENT_TO_WORKER, 5, "Excellent!");

        assertThat(result.getRating()).isEqualTo(5);
        verify(workerRatingPort).updateRating("worker-1", 5.0, 1);
    }

    @Test
    void submitReview_withInvalidRating_shouldThrowDomainException() {
        assertThatThrownBy(() -> reviewService.submitReview("ord-1", "c1", "w1",
                ReviewDirection.CLIENT_TO_WORKER, 6, null))
                .isInstanceOf(DomainException.class).hasMessageContaining("Rating");
    }

    @Test
    void submitReview_whenAlreadyReviewed_shouldThrowDomainException() {
        Review existing = new Review("rev-1", "ord-1", "c1", "w1",
                ReviewDirection.CLIENT_TO_WORKER, 4, null, Instant.now());
        when(reviewRepository.findByOrderIdAndDirection("ord-1", ReviewDirection.CLIENT_TO_WORKER))
                .thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> reviewService.submitReview("ord-1", "c1", "w1",
                ReviewDirection.CLIENT_TO_WORKER, 5, null))
                .isInstanceOf(DomainException.class).hasMessageContaining("Already reviewed");
    }

    @Test
    void submitReview_workerToClient_shouldUpdateClientRating() {
        when(reviewRepository.findByOrderIdAndDirection("ord-1", ReviewDirection.WORKER_TO_CLIENT))
                .thenReturn(Optional.empty());
        when(reviewRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(reviewRepository.findByRevieweeIdAndDirection("client-1", ReviewDirection.WORKER_TO_CLIENT))
                .thenReturn(List.of(new Review("rev-1", "ord-1", "w1", "client-1",
                        ReviewDirection.WORKER_TO_CLIENT, 4, null, Instant.now())));

        reviewService.submitReview("ord-1", "w1", "client-1",
                ReviewDirection.WORKER_TO_CLIENT, 4, null);

        verify(clientRatingPort).updateRating("client-1", 4.0, 1);
    }
}
