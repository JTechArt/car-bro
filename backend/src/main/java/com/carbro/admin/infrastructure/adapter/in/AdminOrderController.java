package com.carbro.admin.infrastructure.adapter.in;

import com.carbro.admin.application.port.in.AdminOrderUseCase;
import com.carbro.orders.domain.model.Order;
import com.carbro.shared.infrastructure.web.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final AdminOrderUseCase adminOrderUseCase;

    @PatchMapping("/{id}/reassign")
    public ResponseEntity<ApiResponse<Order>> reassign(
            @PathVariable String id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(ApiResponse.ok(adminOrderUseCase.reassignWorker(id, body.get("workerId"))));
    }

    @PatchMapping("/{id}/force-cancel")
    public ResponseEntity<ApiResponse<Order>> forceCancel(
            @PathVariable String id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(ApiResponse.ok(adminOrderUseCase.forceCancelOrder(id, body.get("reason"))));
    }

    @PostMapping("/{id}/refund")
    public ResponseEntity<ApiResponse<Order>> refund(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(adminOrderUseCase.issueManualRefund(id)));
    }
}
