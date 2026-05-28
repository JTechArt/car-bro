package com.carbro.payments.infrastructure.adapter.in;

import com.carbro.payments.application.port.in.PaymentMethodUseCase;
import com.carbro.payments.domain.model.PaymentMethod;
import com.carbro.payments.domain.model.PaymentProvider;
import com.carbro.shared.infrastructure.web.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments/methods")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentMethodUseCase paymentMethodUseCase;

    public record AddMethodRequest(@NotNull PaymentProvider provider, @NotBlank String identifier) {}

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentMethod>> addMethod(
            @Valid @RequestBody AddMethodRequest req, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(
                paymentMethodUseCase.addMethod(auth.getName(), req.provider(), req.identifier())));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PaymentMethod>>> getMethods(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(paymentMethodUseCase.getMethods(auth.getName())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> removeMethod(
            @PathVariable String id, Authentication auth) {
        paymentMethodUseCase.removeMethod(id, auth.getName());
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}
