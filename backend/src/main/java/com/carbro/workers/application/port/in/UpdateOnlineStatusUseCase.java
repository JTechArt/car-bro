package com.carbro.workers.application.port.in;

public interface UpdateOnlineStatusUseCase {
    void updateOnlineStatus(String userId, boolean online);
}
