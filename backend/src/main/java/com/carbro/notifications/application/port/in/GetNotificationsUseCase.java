package com.carbro.notifications.application.port.in;

import com.carbro.notifications.domain.model.Notification;
import java.util.List;

public interface GetNotificationsUseCase {
    List<Notification> getNotifications(String userId);
    Notification markRead(String notificationId, String userId);
    void markAllRead(String userId);
}
