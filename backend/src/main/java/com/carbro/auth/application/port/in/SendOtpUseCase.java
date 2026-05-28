package com.carbro.auth.application.port.in;

import com.carbro.auth.domain.model.Role;

public interface SendOtpUseCase {
    void sendOtp(String phone, Role role);
}
