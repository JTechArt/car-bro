package com.carbro.auth.application.service;

import com.carbro.auth.application.port.out.OtpCodeGenerator;
import com.carbro.auth.application.port.out.OtpRepository;
import com.carbro.auth.application.port.out.SmsPort;
import com.carbro.auth.application.port.out.UserRepository;
import com.carbro.auth.domain.model.OtpToken;
import com.carbro.auth.domain.model.Role;
import com.carbro.auth.domain.model.TokenPair;
import com.carbro.auth.domain.model.User;
import com.carbro.auth.application.port.out.TokenPort;
import com.carbro.shared.domain.exception.DomainException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private OtpRepository otpRepository;
    @Mock private SmsPort smsPort;
    @Mock private TokenPort jwtTokenProvider;
    @Mock private OtpCodeGenerator otpCodeGenerator;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        // lenient: only sendOtp tests use this stub; others don't call sendOtp
        lenient().when(otpCodeGenerator.generate(anyString())).thenReturn("123456");
        authService = new AuthService(userRepository, otpRepository, smsPort, jwtTokenProvider, otpCodeGenerator);
    }

    @Test
    void sendOtp_shouldGenerateAndStoreOtpAndSendSms() {
        when(otpRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        authService.sendOtp("+37491000001", Role.CLIENT);

        ArgumentCaptor<OtpToken> captor = ArgumentCaptor.forClass(OtpToken.class);
        verify(otpRepository).save(captor.capture());
        OtpToken saved = captor.getValue();
        assertThat(saved.getPhone()).isEqualTo("+37491000001");
        assertThat(saved.getCode()).hasSize(6);
        verify(smsPort).send(eq("+37491000001"), anyString());
    }

    @Test
    void verifyOtp_withCorrectCode_shouldReturnTokenPair() {
        OtpToken otp = new OtpToken("+37491000001", "123456", Instant.now().plusSeconds(300), 0, Role.CLIENT);
        when(otpRepository.findByPhone("+37491000001")).thenReturn(Optional.of(otp));
        User user = new User(null, "Test", "+37491000001", Role.CLIENT, null, 0.0, 0, "ACTIVE");
        when(userRepository.findByPhone("+37491000001")).thenReturn(Optional.empty());
        when(userRepository.save(any())).thenReturn(user.withId("user-id-1"));
        when(jwtTokenProvider.generateAccessToken(anyString(), anyString())).thenReturn("access-token");
        when(jwtTokenProvider.generateRefreshToken(anyString())).thenReturn("refresh-token");

        TokenPair result = authService.verifyOtp("+37491000001", "123456");

        assertThat(result.accessToken()).isEqualTo("access-token");
        assertThat(result.refreshToken()).isEqualTo("refresh-token");
        verify(otpRepository).delete(otp);
    }

    @Test
    void verifyOtp_withWrongCode_shouldThrowDomainException() {
        OtpToken otp = new OtpToken("+37491000001", "123456", Instant.now().plusSeconds(300), 0, Role.CLIENT);
        when(otpRepository.findByPhone("+37491000001")).thenReturn(Optional.of(otp));

        assertThatThrownBy(() -> authService.verifyOtp("+37491000001", "999999"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Invalid OTP");
    }

    @Test
    void verifyOtp_withExpiredOtp_shouldThrowDomainException() {
        OtpToken expiredOtp = new OtpToken("+37491000001", "123456", Instant.now().minusSeconds(1), 0, Role.CLIENT);
        when(otpRepository.findByPhone("+37491000001")).thenReturn(Optional.of(expiredOtp));

        assertThatThrownBy(() -> authService.verifyOtp("+37491000001", "123456"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("OTP expired");
    }

    @Test
    void refreshToken_withValidToken_shouldReturnNewAccessToken() {
        when(jwtTokenProvider.validateToken("valid-refresh")).thenReturn(true);
        when(jwtTokenProvider.extractTokenType("valid-refresh")).thenReturn("REFRESH");
        when(jwtTokenProvider.extractUserId("valid-refresh")).thenReturn("user-id-1");
        User user = new User("user-id-1", "Test", "+37491000001", Role.CLIENT, null, 0.0, 0, "ACTIVE");
        when(userRepository.findById("user-id-1")).thenReturn(Optional.of(user));
        when(jwtTokenProvider.generateAccessToken("user-id-1", "CLIENT")).thenReturn("new-access-token");
        when(jwtTokenProvider.generateRefreshToken("user-id-1")).thenReturn("new-refresh-token");

        TokenPair result = authService.refreshToken("valid-refresh");

        assertThat(result.accessToken()).isEqualTo("new-access-token");
    }

    @Test
    void refreshToken_withExpiredToken_shouldThrowDomainException() {
        when(jwtTokenProvider.validateToken("expired-refresh")).thenReturn(false);

        assertThatThrownBy(() -> authService.refreshToken("expired-refresh"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Invalid or expired refresh token");
    }

    @Test
    void refreshToken_withAccessToken_shouldThrowDomainException() {
        when(jwtTokenProvider.validateToken("access-token")).thenReturn(true);
        when(jwtTokenProvider.extractTokenType("access-token")).thenReturn("ACCESS");

        assertThatThrownBy(() -> authService.refreshToken("access-token"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Invalid or expired refresh token");
    }

    @Test
    void verifyOtp_withSuspendedUser_shouldThrowForbiddenException() {
        OtpToken otp = new OtpToken("+37491000001", "123456", Instant.now().plusSeconds(300), 0, Role.CLIENT);
        when(otpRepository.findByPhone("+37491000001")).thenReturn(Optional.of(otp));
        User suspended = new User("user-1", "Test", "+37491000001", Role.CLIENT, null, 0.0, 0, "SUSPENDED");
        when(userRepository.findByPhone("+37491000001")).thenReturn(Optional.of(suspended));

        assertThatThrownBy(() -> authService.verifyOtp("+37491000001", "123456"))
                .isInstanceOf(com.carbro.shared.domain.exception.ForbiddenException.class)
                .hasMessageContaining("suspended");
    }
}
