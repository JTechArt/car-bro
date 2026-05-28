package com.carbro.notifications.application.port.out;

import java.util.Optional;

/**
 * Port for retrieving a user's FCM push token.
 * Implemented by the auth module's infrastructure layer.
 */
public interface UserFcmTokenPort {
    /**
     * Returns the FCM token for the given user ID, or empty if the user
     * has no token or does not exist.
     */
    Optional<String> getFcmToken(String userId);
}
