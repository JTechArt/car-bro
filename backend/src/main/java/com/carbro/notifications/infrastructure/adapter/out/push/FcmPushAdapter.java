package com.carbro.notifications.infrastructure.adapter.out.push;

import com.carbro.notifications.application.port.out.*;
import com.google.firebase.messaging.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class FcmPushAdapter implements PushNotificationPort {

    private final UserFcmTokenPort userFcmTokenPort;

    @Override
    public void sendPush(String userId, String title, String body, Map<String, String> data) {
        var tokenOpt = userFcmTokenPort.getFcmToken(userId);
        if (tokenOpt.isEmpty()) {
            log.debug("No FCM token for user {}, skipping push", userId);
            return;
        }
        try {
            Message message = Message.builder()
                    .setToken(tokenOpt.get())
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
            // Do not rethrow — push failures are non-fatal per port contract
        }
    }
}
