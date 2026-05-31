package com.carbro.auth.application.port.out;

public interface OtpCodeGenerator {
    String generate(String phone);
}
