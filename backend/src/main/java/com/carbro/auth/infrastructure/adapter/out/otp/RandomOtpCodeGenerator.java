package com.carbro.auth.infrastructure.adapter.out.otp;

import com.carbro.auth.application.port.out.OtpCodeGenerator;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class RandomOtpCodeGenerator implements OtpCodeGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public String generate(String phone) {
        return String.format("%06d", RANDOM.nextInt(1_000_000));
    }
}
