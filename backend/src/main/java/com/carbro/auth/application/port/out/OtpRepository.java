package com.carbro.auth.application.port.out;

import com.carbro.auth.domain.model.OtpToken;

import java.util.Optional;

public interface OtpRepository {
    OtpToken save(OtpToken otpToken);
    Optional<OtpToken> findByPhone(String phone);
    void delete(OtpToken otpToken);
}
