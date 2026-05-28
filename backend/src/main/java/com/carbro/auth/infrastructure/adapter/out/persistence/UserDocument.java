package com.carbro.auth.infrastructure.adapter.out.persistence;

import com.carbro.auth.domain.model.Role;
import com.carbro.auth.domain.model.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data @NoArgsConstructor @AllArgsConstructor
@Document(collection = "users")
public class UserDocument {
    @Id private String id;
    private String name;
    @Indexed(unique = true) private String phone;
    private Role role;
    private String fcmToken;
    private double ratingAverage;
    private int ratingCount;
    private String status;

    public static UserDocument fromDomain(User user) {
        return new UserDocument(user.getId(), user.getName(), user.getPhone(),
                user.getRole(), user.getFcmToken(), user.getRatingAverage(),
                user.getRatingCount(), user.getStatus());
    }

    public User toDomain() {
        return new User(id, name, phone, role, fcmToken, ratingAverage, ratingCount, status);
    }
}
