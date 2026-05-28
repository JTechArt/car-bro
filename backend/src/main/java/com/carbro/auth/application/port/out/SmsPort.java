package com.carbro.auth.application.port.out;

public interface SmsPort {
    void send(String phone, String message);
}
