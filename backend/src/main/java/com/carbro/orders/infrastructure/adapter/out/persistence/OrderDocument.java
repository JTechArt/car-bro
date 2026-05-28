package com.carbro.orders.infrastructure.adapter.out.persistence;

import com.carbro.orders.domain.model.AssignmentMode;
import com.carbro.orders.domain.model.Order;
import com.carbro.orders.domain.model.OrderLocation;
import com.carbro.orders.domain.model.OrderStatus;
import com.carbro.orders.domain.model.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "orders")
public class OrderDocument {

    @Id
    private String id;
    private String clientId;
    private String workerId;
    private AssignmentMode assignmentMode;
    private OrderStatus status;
    private String locationAddress;
    private double locationLatitude;
    private double locationLongitude;
    private String serviceId;
    private List<String> addOnIds;
    private BigDecimal totalPrice;
    private String promoCode;
    private PaymentStatus paymentStatus;
    private List<String> completionEvidenceUrls;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant completedAt;

    public static OrderDocument fromDomain(Order o) {
        OrderLocation loc = o.getLocation();
        return new OrderDocument(
                o.getId(), o.getClientId(), o.getWorkerId(),
                o.getAssignmentMode(), o.getStatus(),
                loc != null ? loc.address() : null,
                loc != null ? loc.latitude() : 0,
                loc != null ? loc.longitude() : 0,
                o.getServiceId(), o.getAddOnIds(), o.getTotalPrice(), o.getPromoCode(),
                o.getPaymentStatus(), o.getCompletionEvidenceUrls(),
                o.getCreatedAt(), o.getUpdatedAt(), o.getCompletedAt());
    }

    public Order toDomain() {
        return new Order(id, clientId, workerId, assignmentMode, status,
                new OrderLocation(locationAddress, locationLatitude, locationLongitude),
                serviceId, addOnIds, totalPrice, promoCode, paymentStatus,
                completionEvidenceUrls, createdAt, updatedAt, completedAt);
    }
}
