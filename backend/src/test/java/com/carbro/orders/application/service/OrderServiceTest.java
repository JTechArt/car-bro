package com.carbro.orders.application.service;

import com.carbro.orders.application.port.out.*;
import com.carbro.orders.domain.model.*;
import com.carbro.orders.domain.model.Order;
import com.carbro.shared.domain.exception.DomainException;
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
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private PaymentPort paymentPort;
    @Mock private WorkerNotificationPort workerNotificationPort;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, paymentPort, workerNotificationPort);
    }

    @Test
    void createOrder_shouldReturnOrderWithPendingStatus() {
        when(orderRepository.save(any())).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            return new Order("ord-1", o.getClientId(), null, o.getAssignmentMode(), o.getStatus(),
                    o.getLocation(), o.getServiceId(), o.getAddOnIds(), o.getTotalPrice(),
                    null, "AUTHORIZED", new ArrayList<>(), Instant.now(), Instant.now(), null);
        });
        Order result = orderService.createOrder("client-1", "service-1", List.of(),
                new OrderLocation("Test St", 40.18, 44.51), AssignmentMode.AUTO, new BigDecimal("3500"), null);
        assertThat(result.getStatus()).isEqualTo(OrderStatus.PENDING);
        verify(paymentPort).authorizePayment(any(), eq(new BigDecimal("3500")));
    }

    @Test
    void transitionFromPendingToAssigned_shouldSucceed() {
        Order order = buildOrder("ord-1", OrderStatus.PENDING);
        when(orderRepository.findById("ord-1")).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        Order result = orderService.assignWorker("ord-1", "worker-1");
        assertThat(result.getStatus()).isEqualTo(OrderStatus.ASSIGNED);
        assertThat(result.getWorkerId()).isEqualTo("worker-1");
    }

    @Test
    void invalidTransition_fromPendingToInProgress_shouldThrowDomainException() {
        Order order = buildOrder("ord-1", OrderStatus.PENDING);
        when(orderRepository.findById("ord-1")).thenReturn(Optional.of(order));
        assertThatThrownBy(() -> orderService.updateStatus("ord-1", OrderStatus.IN_PROGRESS))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Invalid status transition");
    }

    @Test
    void completeOrder_withoutEvidence_shouldThrowDomainException() {
        Order order = buildOrder("ord-1", OrderStatus.IN_PROGRESS);
        when(orderRepository.findById("ord-1")).thenReturn(Optional.of(order));
        assertThatThrownBy(() -> orderService.completeOrder("ord-1"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("evidence");
    }

    @Test
    void completeOrder_withEvidence_shouldCapturePaymentAndSetCompleted() {
        Order order = new Order("ord-1", "client-1", "worker-1", AssignmentMode.AUTO,
                OrderStatus.IN_PROGRESS, new OrderLocation("addr", 0, 0), "svc-1",
                List.of(), new BigDecimal("3500"), null, "AUTHORIZED",
                List.of("https://s3/photo.jpg"), Instant.now(), Instant.now(), null);
        when(orderRepository.findById("ord-1")).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        Order result = orderService.completeOrder("ord-1");
        assertThat(result.getStatus()).isEqualTo(OrderStatus.COMPLETED);
        verify(paymentPort).capturePayment("ord-1");
    }

    @Test
    void cancelOrder_beforeAssignment_shouldRefundPayment() {
        Order order = buildOrder("ord-1", OrderStatus.PENDING);
        when(orderRepository.findById("ord-1")).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        orderService.cancelOrder("ord-1", "client-1", "Changed mind");
        verify(paymentPort).refundPayment("ord-1");
    }

    @Test
    void cancelOrder_afterAssignment_shouldNotAutoRefund() {
        Order order = buildOrder("ord-1", OrderStatus.ASSIGNED);
        when(orderRepository.findById("ord-1")).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        orderService.cancelOrder("ord-1", "client-1", "Changed mind");
        verify(paymentPort, never()).refundPayment(any());
    }

    private Order buildOrder(String id, OrderStatus status) {
        return new Order(id, "client-1", null, AssignmentMode.AUTO, status,
                new OrderLocation("addr", 0, 0), "svc-1", List.of(),
                new BigDecimal("3500"), null, "AUTHORIZED", new ArrayList<>(),
                Instant.now(), Instant.now(), null);
    }
}
