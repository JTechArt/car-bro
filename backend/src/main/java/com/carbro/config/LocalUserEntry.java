package com.carbro.config;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class LocalUserEntry {
    private String phone;
    private String email;
    private String firstName;
    private String lastName;
    private String role;
    private String otp;

    public String fullName() {
        return firstName + " " + lastName;
    }
}
