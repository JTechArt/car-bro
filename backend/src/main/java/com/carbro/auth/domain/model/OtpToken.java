package com.carbro.auth.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.With;

import java.time.Instant;

@Getter @AllArgsConstructor @With
public class OtpToken {
    private final String phone;
    private final String code;
    private final Instant expiresAt;
    private final int attempts;
    private final Role role;

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }
}
