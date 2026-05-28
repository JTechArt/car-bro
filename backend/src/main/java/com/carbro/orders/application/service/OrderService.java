package com.carbro.orders.application.service;

import com.carbro.notifications.application.port.in.SendNotificationUseCase;
import com.carbro.notifications.domain.model.NotificationType;
import com.carbro.orders.application.port.in.AddEvidenceUseCase;
import com.carbro.orders.application.port.in.CancelOrderUseCase;
import com.carbro.orders.application.port.in.CreateOrderUseCase;
import com.carbro.orders.application.port.in.QueryOrderUseCase;
import com.carbro.orders.application.port.in.UpdateOrderStatusUseCase;
import com.carbro.orders.application.port.out.OrderRepository;
import com.carbro.orders.application.port.out.PaymentPort;
import com.carbro.orders.application.port.out.OrderStatusBroadcastPort;
import com.carbro.orders.application.port.out.WorkerNotificationPort;
import com.carbro.orders.domain.model.AssignmentMode;
import com.carbro.orders.domain.model.Order;
import com.carbro.orders.domain.model.OrderLocation;
import com.carbro.orders.domain.model.OrderStatus;
import com.carbro.orders.domain.model.PaymentStatus;
import com.carbro.shared.domain.exception.DomainException;
import com.carbro.shared.domain.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService implements CreateOrderUseCase, UpdateOrderStatusUseCase,
        CancelOrderUseCase, QueryOrderUseCase, AddEvidenceUseCase {

    private final OrderRepository orderRepository;
    private final PaymentPort paymentPort;
    private final WorkerNotificationPort workerNotificationPort;

    @Nullable
    private OrderStatusBroadcastPort statusBroadcaster;

    @Nullable
    private SendNotificationUseCase notificationService;

    @Autowired(required = false)
    public void setStatusBroadcaster(OrderStatusBroadcastPort statusBroadcaster) {
        this.statusBroadcaster = statusBroadcaster;
    }

    @Autowired(required = false)
    public void setNotificationService(SendNotificationUseCase notificationService) {
        this.notificationService = notificationService;
    }

    private void broadcastIfAvailable(Order order) {
        if (statusBroadcaster != null) statusBroadcaster.broadcastStatusChange(order);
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

    @Override
    public Order createOrder(String clientId, String serviceId, List<String> addOnIds,
                             OrderLocation location, AssignmentMode assignmentMode,
                             BigDecimal totalPrice, String promoCode) {
        String orderId = UUID.randomUUID().toString();
        paymentPort.authorizePayment(orderId, totalPrice);
        Order order = new Order(orderId, clientId, null, assignmentMode, OrderStatus.PENDING,
                location, serviceId, addOnIds != null ? addOnIds : List.of(),
                totalPrice, promoCode, PaymentStatus.AUTHORIZED, new ArrayList<>(),
                Instant.now(), Instant.now(), null);
        return orderRepository.save(order);
    }

    @Override
    public Order updateStatus(String orderId, OrderStatus newStatus) {
        Order order = getOrder(orderId);
        if (!order.canTransitionTo(newStatus)) {
            throw new DomainException("Invalid status transition from " + order.getStatus() + " to " + newStatus);
        }
        Order saved = orderRepository.save(order.withStatus(newStatus).withUpdatedAt(Instant.now()));
        broadcastIfAvailable(saved);
        return saved;
    }

    @Override
    public Order assignWorker(String orderId, String workerId) {
        Order order = getOrder(orderId);
        if (!order.canTransitionTo(OrderStatus.ASSIGNED)) {
            throw new DomainException("Cannot assign worker to order in status: " + order.getStatus());
        }
        Order assigned = orderRepository.save(order.withStatus(OrderStatus.ASSIGNED)
                .withWorkerId(workerId).withUpdatedAt(Instant.now()));
        broadcastIfAvailable(assigned);
        workerNotificationPort.notifyWorker(workerId, orderId);
        notifyIfAvailable(order.getClientId(), NotificationType.ORDER_STATUS_CHANGED,
                "Worker Assigned", "A worker is on the way for your order.", orderId);
        return assigned;
    }

    @Override
    public Order completeOrder(String orderId) {
        Order order = getOrder(orderId);
        if (order.getCompletionEvidenceUrls() == null || order.getCompletionEvidenceUrls().isEmpty()) {
            throw new DomainException("Cannot complete order: at least one evidence file must be uploaded first");
        }
        if (!order.canTransitionTo(OrderStatus.COMPLETED)) {
            throw new DomainException("Invalid status transition from " + order.getStatus() + " to COMPLETED");
        }
        Order completed = order.withStatus(OrderStatus.COMPLETED)
                .withPaymentStatus(PaymentStatus.CAPTURED)
                .withCompletedAt(Instant.now()).withUpdatedAt(Instant.now());
        Order saved = orderRepository.save(completed);
        broadcastIfAvailable(saved);
        paymentPort.capturePayment(orderId);
        notifyIfAvailable(saved.getClientId(), NotificationType.ORDER_STATUS_CHANGED,
                "Order Complete", "Your order has been completed. Please leave a review.", orderId);
        return saved;
    }

    @Override
    public Order cancelOrder(String orderId, String requesterId, String reason) {
        Order order = getOrder(orderId);
        log.info("Order {} cancelled by {} for reason: {}", orderId, requesterId, reason);
        if (!order.canTransitionTo(OrderStatus.CANCELLED)) {
            throw new DomainException("Cannot cancel order in status: " + order.getStatus());
        }
        boolean beforeAssignment = order.getStatus() == OrderStatus.PENDING;
        Order cancelled = orderRepository.save(order.withStatus(OrderStatus.CANCELLED).withUpdatedAt(Instant.now()));
        broadcastIfAvailable(cancelled);
        if (beforeAssignment) {
            paymentPort.refundPayment(orderId);
        }
        if (order.getWorkerId() != null) {
            notifyIfAvailable(order.getWorkerId(), NotificationType.ORDER_STATUS_CHANGED,
                    "Order Cancelled", "An order assigned to you has been cancelled.", orderId);
        }
        return cancelled;
    }

    @Override
    public Order addEvidence(String orderId, String evidenceUrl) {
        Order order = getOrder(orderId);
        List<String> urls = new ArrayList<>(order.getCompletionEvidenceUrls());
        urls.add(evidenceUrl);
        return orderRepository.save(order.withCompletionEvidenceUrls(urls).withUpdatedAt(Instant.now()));
    }

    @Override
    public Optional<Order> findById(String orderId) {
        return orderRepository.findById(orderId);
    }

    @Override
    public List<Order> findByClientId(String clientId) {
        return orderRepository.findByClientId(clientId);
    }

    @Override
    public List<Order> findByWorkerId(String workerId) {
        return orderRepository.findByWorkerId(workerId);
    }

    private Order getOrder(String orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));
    }
}
