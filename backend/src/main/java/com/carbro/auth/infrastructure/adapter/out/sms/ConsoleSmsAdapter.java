package com.carbro.auth.infrastructure.adapter.out.sms;

import com.carbro.auth.application.port.out.SmsPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j @Component
public class ConsoleSmsAdapter implements SmsPort {
    @Override
    public void send(String phone, String message) {
        // Log only destination, never the OTP code itself
        log.info("[SMS] Sending verification code to {}", phone);
    }
}
