package com.carbro.orders.infrastructure.adapter.in;

import com.carbro.orders.application.port.in.AddEvidenceUseCase;
import com.carbro.orders.application.port.in.CancelOrderUseCase;
import com.carbro.orders.application.port.in.CreateOrderUseCase;
import com.carbro.orders.application.port.in.QueryOrderUseCase;
import com.carbro.orders.application.port.in.UpdateOrderStatusUseCase;
import com.carbro.orders.domain.model.AssignmentMode;
import com.carbro.orders.domain.model.Order;
import com.carbro.orders.domain.model.OrderLocation;
import com.carbro.orders.domain.model.OrderStatus;
import com.carbro.shared.domain.exception.NotFoundException;
import com.carbro.shared.infrastructure.web.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final UpdateOrderStatusUseCase updateOrderStatusUseCase;
    private final CancelOrderUseCase cancelOrderUseCase;
    private final QueryOrderUseCase queryOrderUseCase;
    private final AddEvidenceUseCase addEvidenceUseCase;

    public record CreateOrderRequest(
            @NotBlank String serviceId,
            List<String> addOnIds,
            @NotNull OrderLocation location,
            @NotNull AssignmentMode assignmentMode,
            @NotNull @Positive BigDecimal totalPrice,
            String promoCode
    ) {}

    public record StatusUpdateRequest(@NotNull OrderStatus newStatus) {}

    public record CancelRequest(@NotBlank String reason) {}

    public record EvidenceRequest(@NotBlank String evidenceUrl) {}

    @PostMapping
    public ResponseEntity<ApiResponse<Order>> createOrder(
            @Valid @RequestBody CreateOrderRequest req, Authentication auth) {
        Order order = createOrderUseCase.createOrder(auth.getName(), req.serviceId(),
                req.addOnIds(), req.location(), req.assignmentMode(), req.totalPrice(), req.promoCode());
        return ResponseEntity.ok(ApiResponse.ok(order));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Order>> getOrder(@PathVariable String id) {
        Order order = queryOrderUseCase.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found: " + id));
        return ResponseEntity.ok(ApiResponse.ok(order));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Order>> updateStatus(
            @PathVariable String id, @Valid @RequestBody StatusUpdateRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(updateOrderStatusUseCase.updateStatus(id, req.newStatus())));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<Order>> cancel(
            @PathVariable String id, @Valid @RequestBody CancelRequest req, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(cancelOrderUseCase.cancelOrder(id, auth.getName(), req.reason())));
    }

    @PostMapping("/{id}/evidence")
    public ResponseEntity<ApiResponse<Order>> addEvidence(
            @PathVariable String id, @Valid @RequestBody EvidenceRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(addEvidenceUseCase.addEvidence(id, req.evidenceUrl())));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<Order>>> myOrders(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(queryOrderUseCase.findByClientId(auth.getName())));
    }
}
