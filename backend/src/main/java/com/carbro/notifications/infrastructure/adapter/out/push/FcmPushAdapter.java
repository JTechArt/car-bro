package com.carbro.notifications.infrastructure.adapter.out.push;

import com.carbro.auth.application.port.out.UserRepository;
import com.carbro.notifications.application.port.out.PushNotificationPort;
import com.google.firebase.messaging.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class FcmPushAdapter implements PushNotificationPort {

    private final UserRepository userRepository;

    @Override
    public void sendPush(String userId, String title, String body, Map<String, String> data) {
        var userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty() || userOpt.get().getFcmToken() == null) {
            log.debug("No FCM token for user {}, skipping push", userId);
            return;
        }
        String fcmToken = userOpt.get().getFcmToken();
        try {
            Message message = Message.builder()
                    .setToken(fcmToken)
                    .setNotification(Notification.builder()
                            .setTitle(title)
                            .setBody(body)
                            .build())
                    .putAllData(data)
                    .build();
            String response = FirebaseMessaging.getInstance().send(message);
            log.debug("FCM push sent to user {}: {}", userId, response);
        } catch (FirebaseMessagingException e) {
            log.warn("FCM push failed for user {}: {}", userId, e.getMessage());
            throw new RuntimeException("FCM push failed: " + e.getMessage(), e);
        }
    }
}
