package com.carbro.notifications.infrastructure.adapter.out.persistence;

import com.carbro.notifications.domain.model.*;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;

@Data @NoArgsConstructor @AllArgsConstructor
@Document(collection = "notifications")
public class NotificationDocument {
    @Id private String id;
    @Indexed private String userId;
    private String title;
    private String body;
    private NotificationType type;
    private String referenceId;
    private boolean read;
    private Instant createdAt;

    public static NotificationDocument fromDomain(Notification n) {
        return new NotificationDocument(n.getId(), n.getUserId(), n.getTitle(), n.getBody(),
                n.getType(), n.getReferenceId(), n.isRead(), n.getCreatedAt());
    }

    public Notification toDomain() {
        return new Notification(id, userId, title, body, type, referenceId, read, createdAt);
    }
}
