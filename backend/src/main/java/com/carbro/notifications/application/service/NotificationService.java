package com.carbro.notifications.application.service;

import com.carbro.notifications.application.port.in.*;
import com.carbro.notifications.application.port.out.*;
import com.carbro.notifications.domain.model.*;
import com.carbro.shared.domain.exception.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Slf4j @Service @RequiredArgsConstructor
public class NotificationService implements SendNotificationUseCase, GetNotificationsUseCase {

    private final NotificationRepository notificationRepository;
    private final PushNotificationPort pushNotificationPort;

    @Override
    public Notification sendNotification(String userId, NotificationType type,
                                         String title, String body, String referenceId) {
        Notification notification = new Notification(null, userId, title, body, type,
                referenceId, false, Instant.now());
        Notification saved = notificationRepository.save(notification);

        try {
            pushNotificationPort.sendPush(userId, title, body,
                    Map.of("type", type.name(),
                           "referenceId", referenceId != null ? referenceId : ""));
        } catch (Exception e) {
            log.warn("Failed to send push notification to user {}: {}", userId, e.getMessage());
        }

        return saved;
    }

    @Override
    public List<Notification> getNotifications(String userId) {
        return notificationRepository.findByUserId(userId);
    }

    @Override
    public Notification markRead(String notificationId, String userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new NotFoundException("Notification not found: " + notificationId));
        if (!notification.getUserId().equals(userId)) {
            throw new ForbiddenException("Cannot mark another user's notification as read");
        }
        return notificationRepository.save(notification.withRead(true));
    }

    @Override
    public void markAllRead(String userId) {
        notificationRepository.markAllReadByUserId(userId);
    }
}
