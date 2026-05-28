package com.carbro.auth.infrastructure.adapter.in;

import com.carbro.auth.application.port.in.RefreshTokenUseCase;
import com.carbro.auth.application.port.in.SendOtpUseCase;
import com.carbro.auth.application.port.in.VerifyOtpUseCase;
import com.carbro.auth.domain.model.Role;
import com.carbro.auth.domain.model.TokenPair;
import com.carbro.shared.infrastructure.web.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SendOtpUseCase sendOtpUseCase;
    private final VerifyOtpUseCase verifyOtpUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;

    public record SendOtpRequest(
        @NotBlank @Pattern(regexp = "\\+?[0-9]{7,15}", message = "Invalid phone number") String phone,
        Role role
    ) {}
    public record VerifyOtpRequest(@NotBlank String phone, @NotBlank String code) {}
    public record RefreshRequest(@NotBlank String refreshToken) {}

    @PostMapping("/otp/send")
    public ResponseEntity<ApiResponse<Void>> sendOtp(@Valid @RequestBody SendOtpRequest request) {
        sendOtpUseCase.sendOtp(request.phone(), request.role() != null ? request.role() : Role.CLIENT);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/otp/verify")
    public ResponseEntity<ApiResponse<TokenPair>> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        TokenPair tokens = verifyOtpUseCase.verifyOtp(request.phone(), request.code());
        return ResponseEntity.ok(ApiResponse.ok(tokens));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<TokenPair>> refresh(@Valid @RequestBody RefreshRequest request) {
        TokenPair tokens = refreshTokenUseCase.refreshToken(request.refreshToken());
        return ResponseEntity.ok(ApiResponse.ok(tokens));
    }
}
