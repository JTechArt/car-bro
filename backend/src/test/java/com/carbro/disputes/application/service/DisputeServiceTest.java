package com.carbro.disputes.application.service;

import com.carbro.disputes.application.port.out.DisputeRepository;
import com.carbro.disputes.domain.model.Dispute;
import com.carbro.disputes.domain.model.DisputeReason;
import com.carbro.disputes.domain.model.DisputeStatus;
import com.carbro.orders.application.port.out.OrderRepository;
import com.carbro.orders.application.port.out.PaymentPort;
import com.carbro.orders.domain.model.AssignmentMode;
import com.carbro.orders.domain.model.Order;
import com.carbro.orders.domain.model.OrderLocation;
import com.carbro.orders.domain.model.OrderStatus;
import com.carbro.orders.domain.model.PaymentStatus;
import com.carbro.shared.domain.exception.DomainException;
import com.carbro.workers.application.port.out.WorkerProfileRepository;
import com.carbro.workers.domain.model.GeoLocation;
import com.carbro.workers.domain.model.OnlineStatus;
import com.carbro.workers.domain.model.WorkerProfile;
import com.carbro.workers.domain.model.WorkerStatus;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DisputeServiceTest {

    @Mock private DisputeRepository disputeRepository;
    @Mock private OrderRepository orderRepository;
    @Mock private PaymentPort paymentPort;
    @Mock private WorkerProfileRepository workerProfileRepository;
    private DisputeService disputeService;

    @BeforeEach
    void setUp() {
        disputeService = new DisputeService(disputeRepository, orderRepository, paymentPort, workerProfileRepository, 48, 3);
    }

    @Test
    void openDispute_withEvidence_createsOpenDispute() {
        Order order = buildCompletedOrder("ord-1", Instant.now().minusSeconds(60));
        when(orderRepository.findById("ord-1")).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(disputeRepository.save(any())).thenAnswer(inv -> {
            Dispute d = inv.getArgument(0);
            return new Dispute("disp-1", d.getOrderId(), d.getClientId(), d.getWorkerId(),
                    d.getReason(), d.getDescription(), d.getEvidenceUrls(), d.getStatus(),
                    false, null, d.getCreatedAt(), null);
        });

        Dispute result = disputeService.openDispute("ord-1", "client-1", "worker-1",
                DisputeReason.SCRATCH_DAMAGE, "Scratch on door", List.of("https://s3/photo.jpg"));

        assertThat(result.getStatus()).isEqualTo(DisputeStatus.OPEN);
        verify(orderRepository).save(argThat(o -> o.getStatus() == OrderStatus.DISPUTED));
    }

    @Test
    void openDispute_withoutEvidence_throwsDomainException() {
        assertThatThrownBy(() -> disputeService.openDispute("ord-1", "client-1", "worker-1",
                DisputeReason.INCOMPLETE_JOB, null, List.of()))
                .isInstanceOf(DomainException.class).hasMessageContaining("evidence");
    }

    @Test
    void openDispute_afterWindowExpired_throwsDomainException() {
        Order order = buildCompletedOrder("ord-1", Instant.now().minus(java.time.Duration.ofHours(49)));
        when(orderRepository.findById("ord-1")).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> disputeService.openDispute("ord-1", "client-1", "worker-1",
                DisputeReason.NO_SHOW, null, List.of("https://s3/photo.jpg")))
                .isInstanceOf(DomainException.class).hasMessageContaining("window");
    }

    @Test
    void resolveDispute_clientFavor_refundsAndAddsStrike() {
        Dispute open = new Dispute("disp-1", "ord-1", "client-1", "worker-1",
                DisputeReason.SCRATCH_DAMAGE, null, List.of("url"), DisputeStatus.OPEN,
                false, null, Instant.now(), null);
        when(disputeRepository.findById("disp-1")).thenReturn(Optional.of(open));
        when(disputeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        WorkerProfile worker = new WorkerProfile("worker-1", "u1", WorkerStatus.ACTIVE,
                OnlineStatus.ONLINE, new GeoLocation(0, 0), 4.5, 20, 0, 0, null);
        when(workerProfileRepository.findById("worker-1")).thenReturn(Optional.of(worker));
        when(workerProfileRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Dispute resolved = disputeService.resolveDispute("disp-1", DisputeStatus.RESOLVED_CLIENT_FAVOR, "Damage confirmed");

        assertThat(resolved.getStatus()).isEqualTo(DisputeStatus.RESOLVED_CLIENT_FAVOR);
        assertThat(resolved.isStrikeIssued()).isTrue();
        verify(paymentPort).refundPayment("ord-1");
        verify(workerProfileRepository).save(argThat(w -> w.getStrikeCount() == 1));
    }

    @Test
    void resolveDispute_clientFavor_atThreshold_suspendsWorker() {
        Dispute open = new Dispute("disp-1", "ord-1", "client-1", "worker-1",
                DisputeReason.SCRATCH_DAMAGE, null, List.of("url"), DisputeStatus.OPEN,
                false, null, Instant.now(), null);
        when(disputeRepository.findById("disp-1")).thenReturn(Optional.of(open));
        when(disputeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        // Worker already has 2 strikes — one more will hit threshold=3 and trigger suspension
        WorkerProfile worker = new WorkerProfile("worker-1", "u1", WorkerStatus.ACTIVE,
                OnlineStatus.ONLINE, new GeoLocation(0, 0), 4.0, 10, 2, 0, null);
        when(workerProfileRepository.findById("worker-1")).thenReturn(Optional.of(worker));
        when(workerProfileRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        disputeService.resolveDispute("disp-1", DisputeStatus.RESOLVED_CLIENT_FAVOR, "note");

        verify(workerProfileRepository).save(argThat(w ->
                w.getStrikeCount() == 3 && w.getWorkerStatus() == WorkerStatus.SUSPENDED));
    }

    @Test
    void openDispute_whenDisputeAlreadyExists_throwsDomainException() {
        Order order = buildCompletedOrder("ord-1", Instant.now().minusSeconds(60));
        when(orderRepository.findById("ord-1")).thenReturn(Optional.of(order));
        Dispute existing = new Dispute("disp-0", "ord-1", "client-1", "worker-1",
                DisputeReason.NO_SHOW, null, List.of("url"), DisputeStatus.OPEN,
                false, null, Instant.now(), null);
        when(disputeRepository.findByOrderId("ord-1")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> disputeService.openDispute("ord-1", "client-1", "worker-1",
                DisputeReason.SCRATCH_DAMAGE, null, List.of("https://s3/photo.jpg")))
                .isInstanceOf(DomainException.class).hasMessageContaining("already exists");
    }

    @Test
    void openDispute_onNonCompletedOrder_throwsDomainException() {
        Order pendingOrder = new Order("ord-1", "client-1", "worker-1", AssignmentMode.AUTO,
                OrderStatus.PENDING, new OrderLocation("addr", 0, 0),
                "svc-1", List.of(), new BigDecimal("3500"), null,
                PaymentStatus.AUTHORIZED, List.of(), Instant.now(), Instant.now(), null);
        when(orderRepository.findById("ord-1")).thenReturn(Optional.of(pendingOrder));

        assertThatThrownBy(() -> disputeService.openDispute("ord-1", "client-1", "worker-1",
                DisputeReason.NO_SHOW, null, List.of("https://s3/photo.jpg")))
                .isInstanceOf(DomainException.class).hasMessageContaining("completed");
    }

    @Test
    void resolveDispute_whenAlreadyResolved_throwsDomainException() {
        Dispute resolved = new Dispute("disp-1", "ord-1", "client-1", "worker-1",
                DisputeReason.SCRATCH_DAMAGE, null, List.of("url"),
                DisputeStatus.RESOLVED_CLIENT_FAVOR, true, "note", Instant.now(), Instant.now());
        when(disputeRepository.findById("disp-1")).thenReturn(Optional.of(resolved));

        assertThatThrownBy(() -> disputeService.resolveDispute("disp-1",
                DisputeStatus.RESOLVED_WORKER_FAVOR, "changed mind"))
                .isInstanceOf(DomainException.class).hasMessageContaining("Cannot resolve");
    }

    private Order buildCompletedOrder(String id, Instant completedAt) {
        return new Order(id, "client-1", "worker-1", AssignmentMode.AUTO,
                OrderStatus.COMPLETED, new OrderLocation("addr", 0, 0),
                "svc-1", List.of(), new BigDecimal("3500"), null,
                PaymentStatus.CAPTURED, List.of("evidence.jpg"),
                Instant.now().minusSeconds(3600), Instant.now(), completedAt);
    }
}
