package com.carbro.shared.infrastructure.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret",
            "a-very-long-secret-key-for-carbro-app-that-is-at-least-256-bits-long-enough");
        ReflectionTestUtils.setField(jwtTokenProvider, "accessTokenExpiryMs", 900000L);
        ReflectionTestUtils.setField(jwtTokenProvider, "refreshTokenExpiryMs", 2592000000L);
        jwtTokenProvider.init();
    }

    @Test
    void generateAccessToken_shouldContainUserIdAndRole() {
        String token = jwtTokenProvider.generateAccessToken("user123", "CLIENT");
        assertThat(jwtTokenProvider.extractUserId(token)).isEqualTo("user123");
        assertThat(jwtTokenProvider.extractRole(token)).isEqualTo("CLIENT");
    }

    @Test
    void generateRefreshToken_shouldBeValid() {
        String token = jwtTokenProvider.generateRefreshToken("user123");
        assertThat(jwtTokenProvider.validateToken(token)).isTrue();
        assertThat(jwtTokenProvider.extractUserId(token)).isEqualTo("user123");
    }

    @Test
    void validateToken_withExpiredToken_shouldReturnFalse() {
        JwtTokenProvider shortLivedProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(shortLivedProvider, "jwtSecret",
            "a-very-long-secret-key-for-carbro-app-that-is-at-least-256-bits-long-enough");
        ReflectionTestUtils.setField(shortLivedProvider, "accessTokenExpiryMs", 1L);
        ReflectionTestUtils.setField(shortLivedProvider, "refreshTokenExpiryMs", 1L);
        shortLivedProvider.init();
        String token = shortLivedProvider.generateAccessToken("user123", "CLIENT");
        try { Thread.sleep(10); } catch (InterruptedException ignored) {}
        assertThat(shortLivedProvider.validateToken(token)).isFalse();
    }

    @Test
    void validateToken_withMalformedToken_shouldReturnFalse() {
        assertThat(jwtTokenProvider.validateToken("not.a.jwt")).isFalse();
    }

    @Test
    void generateAccessToken_shouldHaveAccessType() {
        String token = jwtTokenProvider.generateAccessToken("user123", "CLIENT");
        assertThat(jwtTokenProvider.extractTokenType(token)).isEqualTo("ACCESS");
    }

    @Test
    void generateRefreshToken_shouldHaveRefreshType() {
        String token = jwtTokenProvider.generateRefreshToken("user123");
        assertThat(jwtTokenProvider.extractTokenType(token)).isEqualTo("REFRESH");
    }
}
