package com.carbro.notifications.infrastructure.adapter.in;

import com.carbro.notifications.application.port.in.*;
import com.carbro.notifications.domain.model.Notification;
import com.carbro.shared.infrastructure.web.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final GetNotificationsUseCase getNotificationsUseCase;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Notification>>> getNotifications(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(getNotificationsUseCase.getNotifications(auth.getName())));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Notification>> markRead(
            @PathVariable String id, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(getNotificationsUseCase.markRead(id, auth.getName())));
    }

    @PatchMapping("/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllRead(Authentication auth) {
        getNotificationsUseCase.markAllRead(auth.getName());
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}
