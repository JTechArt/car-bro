package com.carbro.services.infrastructure.adapter.in;

import com.carbro.services.application.port.in.GetServicesUseCase;
import com.carbro.services.application.port.in.ManageServicesUseCase;
import com.carbro.services.domain.model.CarWashService;
import com.carbro.services.domain.model.ServiceType;
import com.carbro.shared.infrastructure.web.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController @RequiredArgsConstructor
public class ServiceController {
    private final GetServicesUseCase getServicesUseCase;
    private final ManageServicesUseCase manageServicesUseCase;

    public record CreateServiceRequest(
        @NotBlank(message = "Name is required") String name,
        @NotBlank(message = "Description is required") String description,
        @NotNull(message = "Type is required") ServiceType type,
        @NotNull(message = "Price is required") @Positive(message = "Price must be positive") BigDecimal price,
        @NotBlank(message = "Currency is required") String currency,
        @Positive(message = "Duration must be positive") int durationMinutes,
        int displayOrder
    ) {}

    public record UpdateServiceRequest(
        @NotBlank(message = "Name is required") String name,
        String description,
        @NotNull(message = "Type is required") ServiceType type,
        @NotNull(message = "Price is required") @Positive(message = "Price must be positive") BigDecimal price,
        String currency,
        @Positive(message = "Duration must be positive") int durationMinutes,
        int displayOrder,
        boolean active
    ) {}

    @GetMapping("/api/services")
    public ResponseEntity<ApiResponse<List<CarWashService>>> getActiveServices() {
        return ResponseEntity.ok(ApiResponse.ok(getServicesUseCase.getActiveServices()));
    }

    @GetMapping("/api/admin/services")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<CarWashService>>> getAllServices() {
        return ResponseEntity.ok(ApiResponse.ok(manageServicesUseCase.getAllServices()));
    }

    @PostMapping("/api/admin/services")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CarWashService>> createService(@Valid @RequestBody CreateServiceRequest request) {
        CarWashService service = new CarWashService(null, request.name(), request.description(),
                request.type(), request.price(), request.currency() != null ? request.currency() : "AMD",
                request.durationMinutes(), request.displayOrder(), true); // active defaults to true on create
        return ResponseEntity.ok(ApiResponse.ok(manageServicesUseCase.createService(service)));
    }

    @PatchMapping("/api/admin/services/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CarWashService>> updateService(
            @PathVariable String id, @Valid @RequestBody UpdateServiceRequest request) {
        CarWashService service = new CarWashService(null, request.name(), request.description(),
                request.type(), request.price(), request.currency() != null ? request.currency() : "AMD",
                request.durationMinutes(), request.displayOrder(), request.active());
        return ResponseEntity.ok(ApiResponse.ok(manageServicesUseCase.updateService(id, service)));
    }

    @DeleteMapping("/api/admin/services/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteService(@PathVariable String id) {
        manageServicesUseCase.deleteService(id);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}
