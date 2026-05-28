package com.carbro.orders.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.With;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Getter
@AllArgsConstructor
@With
public class Order {
    private final String id;
    private final String clientId;
    private final String workerId;
    private final AssignmentMode assignmentMode;
    private final OrderStatus status;
    private final OrderLocation location;
    private final String serviceId;
    private final List<String> addOnIds;
    private final BigDecimal totalPrice;
    private final String promoCode;
    private final PaymentStatus paymentStatus;
    private final List<String> completionEvidenceUrls;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final Instant completedAt;

    public static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS = Map.of(
        OrderStatus.PENDING,     Set.of(OrderStatus.ASSIGNED, OrderStatus.CANCELLED),
        OrderStatus.ASSIGNED,    Set.of(OrderStatus.EN_ROUTE, OrderStatus.CANCELLED),
        OrderStatus.EN_ROUTE,    Set.of(OrderStatus.IN_PROGRESS, OrderStatus.CANCELLED),
        OrderStatus.IN_PROGRESS, Set.of(OrderStatus.COMPLETED, OrderStatus.CANCELLED),
        OrderStatus.COMPLETED,   Set.of(),
        OrderStatus.CANCELLED,   Set.of(),
        OrderStatus.DISPUTED,    Set.of()
    );

    public boolean canTransitionTo(OrderStatus target) {
        return ALLOWED_TRANSITIONS.getOrDefault(this.status, Set.of()).contains(target);
    }
}
