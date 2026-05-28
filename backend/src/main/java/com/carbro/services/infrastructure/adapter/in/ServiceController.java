package com.carbro.services.infrastructure.adapter.in;

import com.carbro.services.application.port.in.GetServicesUseCase;
import com.carbro.services.application.port.in.ManageServicesUseCase;
import com.carbro.services.domain.model.CarWashService;
import com.carbro.shared.infrastructure.web.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequiredArgsConstructor
public class ServiceController {
    private final GetServicesUseCase getServicesUseCase;
    private final ManageServicesUseCase manageServicesUseCase;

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
    public ResponseEntity<ApiResponse<CarWashService>> createService(@RequestBody CarWashService service) {
        return ResponseEntity.ok(ApiResponse.ok(manageServicesUseCase.createService(service)));
    }

    @PatchMapping("/api/admin/services/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CarWashService>> updateService(@PathVariable String id,
                                                                      @RequestBody CarWashService service) {
        return ResponseEntity.ok(ApiResponse.ok(manageServicesUseCase.updateService(id, service)));
    }

    @DeleteMapping("/api/admin/services/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteService(@PathVariable String id) {
        manageServicesUseCase.deleteService(id);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}
