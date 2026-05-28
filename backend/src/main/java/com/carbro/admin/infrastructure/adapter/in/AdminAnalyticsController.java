package com.carbro.admin.infrastructure.adapter.in;

import com.carbro.admin.application.port.in.AnalyticsUseCase;
import com.carbro.admin.domain.model.Analytics;
import com.carbro.shared.infrastructure.web.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/analytics")
@RequiredArgsConstructor
public class AdminAnalyticsController {

    private final AnalyticsUseCase analyticsUseCase;

    @GetMapping("/revenue")
    public ResponseEntity<ApiResponse<Analytics>> getRevenue(
            @RequestParam(defaultValue = "monthly") String period) {
        return ResponseEntity.ok(ApiResponse.ok(analyticsUseCase.getRevenue(period)));
    }

    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<Analytics>> getOrderStats() {
        return ResponseEntity.ok(ApiResponse.ok(analyticsUseCase.getOrderStats()));
    }

    @GetMapping("/workers/top")
    public ResponseEntity<ApiResponse<Analytics>> getTopWorkers() {
        return ResponseEntity.ok(ApiResponse.ok(analyticsUseCase.getTopWorkers()));
    }

    @GetMapping("/disputes")
    public ResponseEntity<ApiResponse<Analytics>> getDisputeStats() {
        return ResponseEntity.ok(ApiResponse.ok(analyticsUseCase.getDisputeStats()));
    }
}
