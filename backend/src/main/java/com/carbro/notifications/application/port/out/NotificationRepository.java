package com.carbro.notifications.application.port.out;

import com.carbro.notifications.domain.model.Notification;
import java.util.*;

public interface NotificationRepository {
    Notification save(Notification notification);
    Optional<Notification> findById(String id);
    List<Notification> findByUserId(String userId);
    void markAllReadByUserId(String userId);
}
