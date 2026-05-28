package com.carbro.admin.infrastructure.adapter.in;

import com.carbro.admin.application.port.in.AdminWorkerUseCase;
import com.carbro.shared.infrastructure.web.ApiResponse;
import com.carbro.workers.domain.model.WorkerProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/workers")
@RequiredArgsConstructor
public class AdminWorkerController {

    private final AdminWorkerUseCase adminWorkerUseCase;

    @GetMapping
    public ResponseEntity<ApiResponse<List<WorkerProfile>>> listWorkers(
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(ApiResponse.ok(adminWorkerUseCase.listWorkers(status)));
    }

    @PatchMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<WorkerProfile>> approve(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(adminWorkerUseCase.approveWorker(id)));
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<WorkerProfile>> reject(
            @PathVariable String id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(ApiResponse.ok(adminWorkerUseCase.rejectWorker(id, body.get("note"))));
    }

    @PatchMapping("/{id}/suspend")
    public ResponseEntity<ApiResponse<WorkerProfile>> suspend(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(adminWorkerUseCase.suspendWorker(id)));
    }

    @PatchMapping("/{id}/reactivate")
    public ResponseEntity<ApiResponse<WorkerProfile>> reactivate(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(adminWorkerUseCase.reactivateWorker(id)));
    }

    @PatchMapping("/{id}/clear-strikes")
    public ResponseEntity<ApiResponse<WorkerProfile>> clearStrikes(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(adminWorkerUseCase.clearStrikes(id)));
    }
}
