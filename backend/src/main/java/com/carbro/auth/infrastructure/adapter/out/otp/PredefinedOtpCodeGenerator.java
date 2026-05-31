package com.carbro.auth.infrastructure.adapter.out.otp;

import com.carbro.auth.application.port.out.OtpCodeGenerator;
import com.carbro.config.LocalUsersConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Slf4j
@Primary
@Component
@Profile("local")
@RequiredArgsConstructor
public class PredefinedOtpCodeGenerator implements OtpCodeGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final LocalUsersConfig localUsersConfig;

    @Override
    public String generate(String phone) {
        return localUsersConfig.otpForPhone(phone).orElseGet(() -> {
            log.warn("[OTP] No predefined OTP for {} — using random code", phone);
            return String.format("%06d", RANDOM.nextInt(1_000_000));
        });
    }
}
