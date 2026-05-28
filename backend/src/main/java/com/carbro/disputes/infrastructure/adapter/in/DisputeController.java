package com.carbro.disputes.infrastructure.adapter.in;

import com.carbro.disputes.application.port.in.GetDisputesUseCase;
import com.carbro.disputes.application.port.in.OpenDisputeUseCase;
import com.carbro.disputes.application.port.in.ResolveDisputeUseCase;
import com.carbro.disputes.application.port.out.EvidenceStoragePort;
import com.carbro.disputes.domain.model.Dispute;
import com.carbro.disputes.domain.model.DisputeReason;
import com.carbro.disputes.domain.model.DisputeStatus;
import com.carbro.shared.domain.exception.NotFoundException;
import com.carbro.shared.infrastructure.web.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/disputes")
@RequiredArgsConstructor
public class DisputeController {

    private final OpenDisputeUseCase openDisputeUseCase;
    private final ResolveDisputeUseCase resolveDisputeUseCase;
    private final GetDisputesUseCase getDisputesUseCase;
    private final EvidenceStoragePort evidenceStoragePort;

    public record OpenDisputeRequest(
            @NotBlank String orderId,
            @NotBlank String workerId,
            @NotNull DisputeReason reason,
            String description,
            @NotEmpty List<@NotBlank String> evidenceUrls) {}

    public record ResolveDisputeRequest(
            @NotNull DisputeStatus resolution,
            @NotBlank String adminNote) {}

    public record EvidenceUploadUrlRequest(@NotBlank String filename) {}

    @PostMapping
    public ResponseEntity<ApiResponse<Dispute>> openDispute(
            @Valid @RequestBody OpenDisputeRequest req,
            Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(openDisputeUseCase.openDispute(
                req.orderId(), auth.getName(), req.workerId(),
                req.reason(), req.description(), req.evidenceUrls())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Dispute>> getDispute(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(getDisputesUseCase.findById(id)
                .orElseThrow(() -> new NotFoundException("Dispute not found: " + id))));
    }

    @PatchMapping("/{id}/resolve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Dispute>> resolve(
            @PathVariable String id,
            @Valid @RequestBody ResolveDisputeRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(
                resolveDisputeUseCase.resolveDispute(id, req.resolution(), req.adminNote())));
    }

    @GetMapping("/open")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<Dispute>>> openDisputes() {
        return ResponseEntity.ok(ApiResponse.ok(getDisputesUseCase.getOpenDisputes()));
    }

    @PostMapping("/{id}/upload-url")
    public ResponseEntity<ApiResponse<String>> getUploadUrl(
            @PathVariable String id,
            @Valid @RequestBody EvidenceUploadUrlRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(
                evidenceStoragePort.generateUploadUrl(id, req.filename())));
    }
}
