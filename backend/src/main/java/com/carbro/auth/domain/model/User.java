package com.carbro.auth.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.With;

@Getter @AllArgsConstructor @With
public class User {
    private final String id;
    private final String name;
    private final String phone;
    private final Role role;
    private final String fcmToken;
    private final double ratingAverage;
    private final int ratingCount;
    private final String status; // ACTIVE, SUSPENDED
}
