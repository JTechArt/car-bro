package com.carbro.config;

/**
 * Rate limiting configuration constants for OTP endpoints.
 * The actual rate limiting logic lives in RateLimitFilter (per-IP, in-memory buckets).
 *
 * Limits:
 *   - Max 5 OTP send requests per IP per 5-minute window
 *   - Applies to POST /api/auth/otp/send
 */
public final class RateLimitConfig {

    private RateLimitConfig() {}

    public static final int OTP_MAX_REQUESTS = 5;
    public static final long OTP_WINDOW_SECONDS = 300L;
}
