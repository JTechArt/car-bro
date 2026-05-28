package com.carbro.notifications.application.port.in;

import com.carbro.notifications.domain.model.*;

public interface SendNotificationUseCase {
    /**
     * Persists a notification and sends a push notification.
     * Push failures are logged and do NOT throw — the notification is always persisted.
     */
    Notification sendNotification(String userId, NotificationType type,
                                  String title, String body, String referenceId);
}
