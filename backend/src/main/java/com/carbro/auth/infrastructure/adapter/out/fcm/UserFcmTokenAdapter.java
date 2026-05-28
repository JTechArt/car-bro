package com.carbro.auth.infrastructure.adapter.out.fcm;

import com.carbro.auth.application.port.out.UserRepository;
import com.carbro.notifications.application.port.out.UserFcmTokenPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserFcmTokenAdapter implements UserFcmTokenPort {

    private final UserRepository userRepository;

    @Override
    public Optional<String> getFcmToken(String userId) {
        return userRepository.findById(userId)
                .map(user -> user.getFcmToken())
                .filter(token -> token != null && !token.isBlank());
    }
}
