package com.carbro.disputes.application.service;

import com.carbro.disputes.application.port.in.GetDisputesUseCase;
import com.carbro.disputes.application.port.in.OpenDisputeUseCase;
import com.carbro.disputes.application.port.in.ResolveDisputeUseCase;
import com.carbro.disputes.application.port.out.DisputeRepository;
import com.carbro.disputes.domain.model.Dispute;
import com.carbro.disputes.domain.model.DisputeReason;
import com.carbro.disputes.domain.model.DisputeStatus;
import com.carbro.notifications.application.port.in.SendNotificationUseCase;
import com.carbro.notifications.domain.model.NotificationType;
import com.carbro.orders.application.port.out.OrderRepository;
import com.carbro.orders.application.port.out.PaymentPort;
import com.carbro.orders.domain.model.OrderStatus;
import com.carbro.shared.domain.exception.DomainException;
import com.carbro.shared.domain.exception.NotFoundException;
import com.carbro.workers.application.port.out.WorkerProfileRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * Coordinates dispute lifecycle across the orders and workers modules.
 * Cross-module dependencies (OrderRepository, PaymentPort, WorkerProfileRepository)
 * are intentional — disputes is a coordination concern that spans both domains.
 */
@Slf4j
@Service
public class DisputeService implements OpenDisputeUseCase, ResolveDisputeUseCase, GetDisputesUseCase {

    private final DisputeRepository disputeRepository;
    private final OrderRepository orderRepository;
    private final PaymentPort paymentPort;
    private final WorkerProfileRepository workerProfileRepository;
    private final int disputeWindowHours;
    private final int strikeThreshold;

    @Nullable
    private SendNotificationUseCase notificationService;

    @Autowired(required = false)
    public void setNotificationService(SendNotificationUseCase notificationService) {
        this.notificationService = notificationService;
    }

    private void notifyIfAvailable(String userId, NotificationType type, String title, String body, String refId) {
        if (notificationService != null) {
            try {
                notificationService.sendNotification(userId, type, title, body, refId);
            } catch (Exception e) {
                log.warn("Notification failed: {}", e.getMessage());
            }
        }
    }

    public DisputeService(DisputeRepository disputeRepository,
                          OrderRepository orderRepository,
                          PaymentPort paymentPort,
                          WorkerProfileRepository workerProfileRepository,
                          @Value("${carbro.dispute.window-hours:48}") int disputeWindowHours,
                          @Value("${carbro.dispute.strike-threshold:3}") int strikeThreshold) {
        this.disputeRepository = disputeRepository;
        this.orderRepository = orderRepository;
        this.paymentPort = paymentPort;
        this.workerProfileRepository = workerProfileRepository;
        this.disputeWindowHours = disputeWindowHours;
        this.strikeThreshold = strikeThreshold;
    }

    @Override
    public Dispute openDispute(String orderId, String clientId, String workerId,
                               DisputeReason reason, String description, List<String> evidenceUrls) {
        if (evidenceUrls == null || evidenceUrls.isEmpty()) {
            throw new DomainException("At least one evidence file is required to open a dispute");
        }

        var order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));

        if (order.getStatus() != com.carbro.orders.domain.model.OrderStatus.COMPLETED) {
            throw new DomainException("Disputes can only be opened on completed orders, current status: " + order.getStatus());
        }

        Instant reference = order.getCompletedAt() != null ? order.getCompletedAt() : order.getCreatedAt();
        if (Instant.now().isAfter(reference.plus(disputeWindowHours, ChronoUnit.HOURS))) {
            throw new DomainException("Dispute window has closed (" + disputeWindowHours + "h after completion)");
        }

        disputeRepository.findByOrderId(orderId).ifPresent(existing -> {
            throw new DomainException("A dispute already exists for order: " + orderId);
        });

        Dispute dispute = new Dispute(null, orderId, clientId, workerId, reason,
                description, evidenceUrls, DisputeStatus.OPEN, false, null,
                Instant.now(), null);
        Dispute saved = disputeRepository.save(dispute);

        // Mark order as DISPUTED
        orderRepository.save(order.withStatus(OrderStatus.DISPUTED).withUpdatedAt(Instant.now()));

        log.info("Dispute {} opened for order {} by client {}", saved.getId(), orderId, clientId);

        return saved;
    }

    @Override
    public Dispute resolveDispute(String disputeId, DisputeStatus resolution, String adminNote) {
        Dispute dispute = disputeRepository.findById(disputeId)
                .orElseThrow(() -> new NotFoundException("Dispute not found: " + disputeId));

        if (dispute.getStatus() != DisputeStatus.OPEN && dispute.getStatus() != DisputeStatus.ESCALATED) {
            throw new DomainException("Cannot resolve dispute in status: " + dispute.getStatus());
        }

        boolean strikeIssued = false;

        if (resolution == DisputeStatus.RESOLVED_CLIENT_FAVOR) {
            paymentPort.refundPayment(dispute.getOrderId());
            strikeIssued = applyStrikeToWorker(dispute.getWorkerId());
        }

        Dispute resolved = dispute.withStatus(resolution)
                .withAdminNote(adminNote)
                .withStrikeIssued(strikeIssued)
                .withResolvedAt(Instant.now());
        Dispute saved = disputeRepository.save(resolved);
        notifyIfAvailable(dispute.getClientId(), NotificationType.DISPUTE_RESOLVED,
                "Dispute Resolved", "Your dispute for order " + dispute.getOrderId() + " has been resolved.", disputeId);
        return saved;
    }

    @Override
    public List<Dispute> getOpenDisputes() {
        return disputeRepository.findByStatus(DisputeStatus.OPEN);
    }

    @Override
    public Optional<Dispute> findById(String id) {
        return disputeRepository.findById(id);
    }

    private boolean applyStrikeToWorker(String workerId) {
        var workerOpt = workerProfileRepository.findById(workerId);
        if (workerOpt.isEmpty()) {
            log.warn("Cannot apply strike: worker profile not found for workerId={}", workerId);
            return false;
        }
        var worker = workerOpt.get();
        int newCount = worker.getStrikeCount() + 1;
        var updated = worker.withStrikeCount(newCount);
        if (newCount >= strikeThreshold) {
            updated = updated.withWorkerStatus(com.carbro.workers.domain.model.WorkerStatus.SUSPENDED);
            log.info("Worker {} suspended after {} strikes", workerId, newCount);
        }
        workerProfileRepository.save(updated);
        return true;
    }
}
