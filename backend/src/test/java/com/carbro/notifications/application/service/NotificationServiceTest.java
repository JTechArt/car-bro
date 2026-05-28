package com.carbro.notifications.application.service;

import com.carbro.notifications.application.port.out.*;
import com.carbro.notifications.domain.model.*;
import com.carbro.shared.domain.exception.ForbiddenException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock private NotificationRepository notificationRepository;
    @Mock private PushNotificationPort pushNotificationPort;
    private NotificationService notificationService;

    @BeforeEach void setUp() {
        notificationService = new NotificationService(notificationRepository, pushNotificationPort);
    }

    @Test
    void sendNotification_persistsAndSendsPush() {
        when(notificationRepository.save(any())).thenAnswer(inv -> {
            Notification n = inv.getArgument(0);
            return new Notification("notif-1", n.getUserId(), n.getTitle(), n.getBody(),
                    n.getType(), n.getReferenceId(), false, Instant.now());
        });

        Notification result = notificationService.sendNotification("user-1",
                NotificationType.ORDER_STATUS_CHANGED, "Order Update", "Your washer is en route", "ord-1");

        assertThat(result.getId()).isEqualTo("notif-1");
        assertThat(result.isRead()).isFalse();
        verify(notificationRepository).save(any());
        verify(pushNotificationPort).sendPush(eq("user-1"), eq("Order Update"),
                eq("Your washer is en route"), any());
    }

    @Test
    void sendNotification_whenPushFails_doesNotThrow() {
        when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        doThrow(new RuntimeException("FCM unavailable"))
                .when(pushNotificationPort).sendPush(any(), any(), any(), any());

        // Must not throw
        assertThatNoException().isThrownBy(() ->
            notificationService.sendNotification("user-1", NotificationType.ORDER_STATUS_CHANGED,
                    "t", "b", null));
        verify(notificationRepository).save(any());
    }

    @Test
    void markRead_whenOwner_setsReadTrue() {
        Notification unread = new Notification("n1", "user-1", "t", "b",
                NotificationType.REVIEW_RECEIVED, null, false, Instant.now());
        when(notificationRepository.findById("n1")).thenReturn(Optional.of(unread));
        when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Notification result = notificationService.markRead("n1", "user-1");

        assertThat(result.isRead()).isTrue();
    }

    @Test
    void markRead_whenNotOwner_throwsForbiddenException() {
        Notification unread = new Notification("n1", "user-1", "t", "b",
                NotificationType.REVIEW_RECEIVED, null, false, Instant.now());
        when(notificationRepository.findById("n1")).thenReturn(Optional.of(unread));

        assertThatThrownBy(() -> notificationService.markRead("n1", "other-user"))
                .isInstanceOf(ForbiddenException.class);
    }
}
