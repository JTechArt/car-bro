package com.carbro.admin.infrastructure.adapter.in;

import com.carbro.auth.application.port.out.TokenPort;
import com.carbro.auth.application.port.out.UserRepository;
import com.carbro.auth.domain.model.Role;
import com.carbro.auth.domain.model.User;
import com.carbro.config.LocalUsersConfig;
import com.carbro.config.LocalUserEntry;
import com.carbro.shared.domain.exception.ForbiddenException;
import com.carbro.shared.domain.exception.NotFoundException;
import com.carbro.shared.infrastructure.web.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/admin")
@RequiredArgsConstructor
public class AdminAuthController {

    private final UserRepository userRepository;
    private final TokenPort tokenPort;

    // Optional: only present when spring.profiles.active=local (DataSeeder profile)
    @Nullable
    @Autowired(required = false)
    private LocalUsersConfig localUsersConfig;

    public record AdminLoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password   // password field kept for UI compatibility; not validated in local dev
    ) {}

    public record AdminInfo(String id, String email, String name) {}

    public record AdminLoginResponse(String token, AdminInfo admin) {}

    /**
     * Admin login for local development.
     * Validates email against seeded test users with ADMIN role.
     * Password is not checked — use any value (e.g. the OTP from TEST_USERS.md).
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AdminLoginResponse>> login(
            @Valid @RequestBody AdminLoginRequest req) {

        if (localUsersConfig == null) {
            throw new ForbiddenException(
                "Admin login requires local test users. Add SPRING_PROFILES_ACTIVE=local to your environment.");
        }

        LocalUserEntry entry = localUsersConfig.all().stream()
                .filter(e -> req.email().equals(e.getEmail()) && "ADMIN".equals(e.getRole()))
                .findFirst()
                .orElseThrow(() -> new ForbiddenException("Invalid admin credentials"));

        User user = userRepository.findByPhone(entry.getPhone())
                .orElseThrow(() -> new NotFoundException(
                        "Admin user not seeded. Start backend with profile 'local' first."));

        if (!Role.ADMIN.equals(user.getRole())) {
            throw new ForbiddenException("Not an admin account");
        }

        String accessToken = tokenPort.generateAccessToken(user.getId(), user.getRole().name());

        AdminInfo adminInfo = new AdminInfo(
                user.getId(),
                entry.getEmail(),
                user.getName()
        );

        return ResponseEntity.ok(ApiResponse.ok(new AdminLoginResponse(accessToken, adminInfo)));
    }
}
