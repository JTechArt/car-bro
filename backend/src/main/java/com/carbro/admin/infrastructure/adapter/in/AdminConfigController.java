package com.carbro.admin.infrastructure.adapter.in;

import com.carbro.admin.application.port.in.SystemConfigUseCase;
import com.carbro.admin.domain.model.SystemConfig;
import com.carbro.shared.infrastructure.web.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/config")
@RequiredArgsConstructor
public class AdminConfigController {

    private final SystemConfigUseCase systemConfigUseCase;

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, String>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(systemConfigUseCase.getAll()));
    }

    @PutMapping("/{key}")
    public ResponseEntity<ApiResponse<SystemConfig>> update(
            @PathVariable String key, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(ApiResponse.ok(systemConfigUseCase.update(key, body.get("value"))));
    }
}
