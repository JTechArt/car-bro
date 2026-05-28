package com.carbro.reviews.application.service;

import com.carbro.auth.application.port.out.UserRepository;
import com.carbro.auth.domain.model.Role;
import com.carbro.auth.domain.model.User;
import com.carbro.reviews.application.port.out.ReviewRepository;
import com.carbro.reviews.domain.model.*;
import com.carbro.shared.domain.exception.DomainException;
import com.carbro.workers.application.port.out.WorkerProfileRepository;
import com.carbro.workers.domain.model.*;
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
    @Mock private WorkerProfileRepository workerProfileRepository;
    @Mock private UserRepository userRepository;
    private ReviewService reviewService;

    @BeforeEach
    void setUp() {
        reviewService = new ReviewService(reviewRepository, workerProfileRepository, userRepository);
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
        WorkerProfile worker = new WorkerProfile("worker-1", "user-w1", WorkerStatus.ACTIVE,
                OnlineStatus.ONLINE, new GeoLocation(0, 0), 0.0, 0, 0, 0, null);
        when(workerProfileRepository.findById("worker-1")).thenReturn(Optional.of(worker));
        when(workerProfileRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Review result = reviewService.submitReview("ord-1", "client-1", "worker-1",
                ReviewDirection.CLIENT_TO_WORKER, 5, "Excellent!");

        assertThat(result.getRating()).isEqualTo(5);
        verify(workerProfileRepository).save(argThat(w -> w.getRatingAverage() == 5.0 && w.getRatingCount() == 1));
    }

    @Test
    void submitReview_withInvalidRating_shouldThrowDomainException() {
        assertThatThrownBy(() -> reviewService.submitReview("ord-1", "client-1", "worker-1",
                ReviewDirection.CLIENT_TO_WORKER, 6, null))
                .isInstanceOf(DomainException.class).hasMessageContaining("Rating");
    }

    @Test
    void submitReview_whenAlreadyReviewed_shouldThrowDomainException() {
        Review existing = new Review("rev-1", "ord-1", "client-1", "worker-1",
                ReviewDirection.CLIENT_TO_WORKER, 4, null, Instant.now());
        when(reviewRepository.findByOrderIdAndDirection("ord-1", ReviewDirection.CLIENT_TO_WORKER))
                .thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> reviewService.submitReview("ord-1", "client-1", "worker-1",
                ReviewDirection.CLIENT_TO_WORKER, 5, null))
                .isInstanceOf(DomainException.class).hasMessageContaining("Already reviewed");
    }

    @Test
    void submitReview_workerToClient_shouldUpdateClientRating() {
        when(reviewRepository.findByOrderIdAndDirection("ord-1", ReviewDirection.WORKER_TO_CLIENT))
                .thenReturn(Optional.empty());
        when(reviewRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(reviewRepository.findByRevieweeIdAndDirection("client-1", ReviewDirection.WORKER_TO_CLIENT))
                .thenReturn(List.of(new Review("rev-1", "ord-1", "worker-1", "client-1",
                        ReviewDirection.WORKER_TO_CLIENT, 4, null, Instant.now())));
        User client = new User("client-1", "Ani", "+374", Role.CLIENT, null, 0.0, 0, "ACTIVE");
        when(userRepository.findById("client-1")).thenReturn(Optional.of(client));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        reviewService.submitReview("ord-1", "worker-1", "client-1",
                ReviewDirection.WORKER_TO_CLIENT, 4, null);

        verify(userRepository).save(argThat(u -> u.getRatingAverage() == 4.0 && u.getRatingCount() == 1));
    }
}
