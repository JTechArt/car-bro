package com.carbro.auth.application.service;

import com.carbro.auth.application.port.in.RefreshTokenUseCase;
import com.carbro.auth.application.port.in.SendOtpUseCase;
import com.carbro.auth.application.port.in.VerifyOtpUseCase;
import com.carbro.auth.application.port.out.OtpRepository;
import com.carbro.auth.application.port.out.SmsPort;
import com.carbro.auth.application.port.out.UserRepository;
import com.carbro.auth.domain.model.OtpToken;
import com.carbro.auth.domain.model.Role;
import com.carbro.auth.domain.model.TokenPair;
import com.carbro.auth.domain.model.User;
import com.carbro.auth.application.port.out.TokenPort;
import com.carbro.shared.domain.exception.DomainException;
import com.carbro.shared.domain.exception.ForbiddenException;
import com.carbro.shared.domain.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService implements SendOtpUseCase, VerifyOtpUseCase, RefreshTokenUseCase {

    private final UserRepository userRepository;
    private final OtpRepository otpRepository;
    private final SmsPort smsPort;
    private final TokenPort jwtTokenProvider;

    private static final int OTP_TTL_SECONDS = 300;
    private static final int MAX_ATTEMPTS = 3;
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public void sendOtp(String phone, Role role) {
        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        OtpToken otp = new OtpToken(phone, code, Instant.now().plusSeconds(OTP_TTL_SECONDS), 0, role);
        otpRepository.save(otp);
        smsPort.send(phone, "Your Car-bro verification code is: " + code);
        log.info("OTP sent to {}", phone);
    }

    @Override
    public TokenPair verifyOtp(String phone, String code) {
        OtpToken otp = otpRepository.findByPhone(phone)
                .orElseThrow(() -> new DomainException("No OTP found for this phone number"));

        if (otp.isExpired()) {
            throw new DomainException("OTP expired. Please request a new one.");
        }

        if (otp.getAttempts() >= MAX_ATTEMPTS) {
            throw new DomainException("Too many failed attempts. Please request a new OTP.");
        }

        if (!otp.getCode().equals(code)) {
            otpRepository.save(otp.withAttempts(otp.getAttempts() + 1));
            throw new DomainException("Invalid OTP code");
        }

        otpRepository.delete(otp);

        User user = userRepository.findByPhone(phone)
                .orElseGet(() -> {
                    User newUser = new User(null, "", phone, otp.getRole(), null, 0.0, 0, "ACTIVE");
                    return userRepository.save(newUser);
                });

        // Reject suspended accounts
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new ForbiddenException("This account has been suspended");
        }

        return new TokenPair(
                jwtTokenProvider.generateAccessToken(user.getId(), user.getRole().name()),
                jwtTokenProvider.generateRefreshToken(user.getId())
        );
    }

    @Override
    public TokenPair refreshToken(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new DomainException("Invalid or expired refresh token");
        }
        // Reject access tokens presented to the refresh endpoint
        String tokenType = jwtTokenProvider.extractTokenType(refreshToken);
        if (!"REFRESH".equals(tokenType)) {
            throw new DomainException("Invalid or expired refresh token");
        }
        String userId = jwtTokenProvider.extractUserId(refreshToken);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        return new TokenPair(
                jwtTokenProvider.generateAccessToken(user.getId(), user.getRole().name()),
                jwtTokenProvider.generateRefreshToken(user.getId())
        );
    }
}
