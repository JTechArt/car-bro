package com.carbro.workers.application.port.in;

public interface UpdateLocationUseCase {
    void updateLocation(String userId, double latitude, double longitude);
}
