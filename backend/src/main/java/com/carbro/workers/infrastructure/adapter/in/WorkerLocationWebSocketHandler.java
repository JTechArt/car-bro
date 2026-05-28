package com.carbro.workers.infrastructure.adapter.in;

import com.carbro.workers.application.port.in.UpdateLocationUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Slf4j
@Controller
@RequiredArgsConstructor
public class WorkerLocationWebSocketHandler {

    private final UpdateLocationUseCase updateLocationUseCase;

    public record LocationMessage(double latitude, double longitude) {}

    @MessageMapping("/worker/location")
    public void handleLocationUpdate(@Payload LocationMessage message, Principal principal) {
        if (principal == null) {
            log.warn("Unauthenticated WebSocket location update ignored");
            return;
        }
        updateLocationUseCase.updateLocation(principal.getName(), message.latitude(), message.longitude());
        log.debug("Location updated for worker {}: {}, {}",
                principal.getName(), message.latitude(), message.longitude());
    }
}
