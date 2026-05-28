package com.carbro.workers.infrastructure.adapter.in;

import com.carbro.shared.infrastructure.web.ApiResponse;
import com.carbro.workers.application.port.in.RegisterWorkerUseCase;
import com.carbro.workers.application.port.in.ReactivateWorkerUseCase;
import com.carbro.workers.application.port.in.UpdateLocationUseCase;
import com.carbro.workers.application.port.in.UpdateOnlineStatusUseCase;
import com.carbro.workers.application.port.out.NearbyWorkerQuery;
import com.carbro.workers.domain.model.WorkerProfile;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workers")
@RequiredArgsConstructor
public class WorkerController {

    private final RegisterWorkerUseCase registerWorkerUseCase;
    private final UpdateOnlineStatusUseCase updateOnlineStatusUseCase;
    private final UpdateLocationUseCase updateLocationUseCase;
    private final ReactivateWorkerUseCase reactivateWorkerUseCase;
    private final NearbyWorkerQuery nearbyWorkerQuery;

    public record RegisterRequest(@NotBlank String name, @NotBlank String phone, String idPhotoUrl) {}
    public record OnlineStatusRequest(boolean online) {}
    public record LocationRequest(double latitude, double longitude) {}

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<WorkerProfile>> register(
            @Valid @RequestBody RegisterRequest req, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(
                registerWorkerUseCase.registerWorker(auth.getName(), req.name(), req.phone(), req.idPhotoUrl())));
    }

    @PatchMapping("/me/status")
    public ResponseEntity<ApiResponse<Void>> updateStatus(
            @RequestBody OnlineStatusRequest req, Authentication auth) {
        updateOnlineStatusUseCase.updateOnlineStatus(auth.getName(), req.online());
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PatchMapping("/me/location")
    public ResponseEntity<ApiResponse<Void>> updateLocation(
            @RequestBody LocationRequest req, Authentication auth) {
        updateLocationUseCase.updateLocation(auth.getName(), req.latitude(), req.longitude());
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/me/reactivate")
    public ResponseEntity<ApiResponse<Void>> reactivate(Authentication auth) {
        reactivateWorkerUseCase.reactivate(auth.getName());
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @GetMapping("/nearby")
    public ResponseEntity<ApiResponse<List<WorkerProfile>>> nearby(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam(defaultValue = "5.0") double radiusKm) {
        return ResponseEntity.ok(ApiResponse.ok(
                nearbyWorkerQuery.findNearbyOnlineWorkers(latitude, longitude, radiusKm)));
    }
}
