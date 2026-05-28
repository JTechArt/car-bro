package com.carbro.reviews.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.With;
import java.time.Instant;

@Getter @AllArgsConstructor @With
public class Review {
    private final String id;
    private final String orderId;
    private final String reviewerId;
    private final String revieweeId;
    private final ReviewDirection direction;
    private final int rating;       // 1-5
    private final String comment;   // nullable
    private final Instant createdAt;
}
