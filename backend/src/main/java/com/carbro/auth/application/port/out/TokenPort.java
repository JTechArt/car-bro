package com.carbro.auth.application.port.out;

public interface TokenPort {
    String generateAccessToken(String userId, String role);
    String generateRefreshToken(String userId);
    boolean validateToken(String token);
    String extractUserId(String token);
    String extractTokenType(String token);
}
