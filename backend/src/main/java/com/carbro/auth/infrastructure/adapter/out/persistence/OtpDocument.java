package com.carbro.auth.infrastructure.adapter.out.persistence;

import com.carbro.auth.domain.model.OtpToken;
import com.carbro.auth.domain.model.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data @NoArgsConstructor @AllArgsConstructor
@Document(collection = "otp_tokens")
public class OtpDocument {
    @Id private String id;
    @Indexed(unique = true) private String phone;
    private String code;
    private Instant expiresAt;
    private int attempts;
    private Role role;

    public static OtpDocument fromDomain(OtpToken token) {
        return new OtpDocument(null, token.getPhone(), token.getCode(),
                token.getExpiresAt(), token.getAttempts(), token.getRole());
    }

    public OtpToken toDomain() {
        return new OtpToken(phone, code, expiresAt, attempts, role);
    }
}
