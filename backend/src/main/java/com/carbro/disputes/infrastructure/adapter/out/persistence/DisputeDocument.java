package com.carbro.disputes.infrastructure.adapter.out.persistence;

import com.carbro.disputes.domain.model.Dispute;
import com.carbro.disputes.domain.model.DisputeReason;
import com.carbro.disputes.domain.model.DisputeStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "disputes")
public class DisputeDocument {

    @Id
    private String id;
    private String orderId;
    private String clientId;
    private String workerId;
    private DisputeReason reason;
    private String description;
    private List<String> evidenceUrls;
    private DisputeStatus status;
    private boolean strikeIssued;
    private String adminNote;
    private Instant createdAt;
    private Instant resolvedAt;

    public static DisputeDocument fromDomain(Dispute d) {
        return new DisputeDocument(
                d.getId(), d.getOrderId(), d.getClientId(), d.getWorkerId(),
                d.getReason(), d.getDescription(), d.getEvidenceUrls(), d.getStatus(),
                d.isStrikeIssued(), d.getAdminNote(), d.getCreatedAt(), d.getResolvedAt());
    }

    public Dispute toDomain() {
        return new Dispute(id, orderId, clientId, workerId, reason, description,
                evidenceUrls, status, strikeIssued, adminNote, createdAt, resolvedAt);
    }
}
