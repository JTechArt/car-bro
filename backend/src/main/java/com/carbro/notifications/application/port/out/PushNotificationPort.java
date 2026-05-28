package com.carbro.notifications.application.port.out;

import java.util.Map;

public interface PushNotificationPort {
    /**
     * Sends a push notification to the user's FCM token.
     * May throw exceptions which callers should handle gracefully.
     */
    void sendPush(String userId, String title, String body, Map<String, String> data);
}
