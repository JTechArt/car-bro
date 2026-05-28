package com.carbro.reviews.infrastructure.adapter.in;

import com.carbro.reviews.application.port.in.GetReviewsUseCase;
import com.carbro.reviews.application.port.in.SubmitReviewUseCase;
import com.carbro.reviews.domain.model.Review;
import com.carbro.reviews.domain.model.ReviewDirection;
import com.carbro.shared.infrastructure.web.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final SubmitReviewUseCase submitReviewUseCase;
    private final GetReviewsUseCase getReviewsUseCase;

    public record SubmitReviewRequest(
        @NotBlank String orderId,
        @NotBlank String revieweeId,
        @NotNull ReviewDirection direction,
        @Min(1) @Max(5) int rating,
        String comment
    ) {}

    @PostMapping
    public ResponseEntity<ApiResponse<Review>> submitReview(
            @Valid @RequestBody SubmitReviewRequest req, Authentication auth) {
        Review review = submitReviewUseCase.submitReview(req.orderId(), auth.getName(),
                req.revieweeId(), req.direction(), req.rating(), req.comment());
        return ResponseEntity.ok(ApiResponse.ok(review));
    }

    @GetMapping("/worker/{workerId}")
    public ResponseEntity<ApiResponse<List<Review>>> workerReviews(@PathVariable String workerId) {
        return ResponseEntity.ok(ApiResponse.ok(getReviewsUseCase.getWorkerReviews(workerId)));
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<ApiResponse<List<Review>>> clientReviews(@PathVariable String clientId) {
        return ResponseEntity.ok(ApiResponse.ok(getReviewsUseCase.getClientReviews(clientId)));
    }
}
