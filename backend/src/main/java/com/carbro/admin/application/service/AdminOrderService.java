package com.carbro.admin.application.service;

import com.carbro.admin.application.port.in.AdminOrderUseCase;
import com.carbro.orders.application.port.in.QueryOrderUseCase;
import com.carbro.orders.application.port.out.OrderRepository;
import com.carbro.orders.application.port.out.PaymentPort;
import com.carbro.orders.domain.model.*;
import com.carbro.shared.domain.exception.DomainException;
import com.carbro.shared.domain.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.Instant;

@Service @RequiredArgsConstructor
public class AdminOrderService implements AdminOrderUseCase {

    private final QueryOrderUseCase queryOrderUseCase;
    private final OrderRepository orderRepository;
    private final PaymentPort paymentPort;

    @Override
    public Order reassignWorker(String orderId, String newWorkerId) {
        Order order = getOrder(orderId);
        if (order.getStatus() == OrderStatus.COMPLETED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new DomainException("Cannot reassign worker on a " + order.getStatus() + " order");
        }
        return orderRepository.save(order.withWorkerId(newWorkerId).withUpdatedAt(Instant.now()));
    }

    @Override
    public Order forceCancelOrder(String orderId, String reason) {
        Order order = getOrder(orderId);
        if (order.getStatus() == OrderStatus.COMPLETED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new DomainException("Order is already " + order.getStatus());
        }
        Order cancelled = orderRepository.save(order.withStatus(OrderStatus.CANCELLED).withUpdatedAt(Instant.now()));
        if (order.getStatus() == OrderStatus.PENDING || order.getStatus() == OrderStatus.ASSIGNED) {
            paymentPort.refundPayment(orderId);
        }
        return cancelled;
    }

    @Override
    public Order issueManualRefund(String orderId) {
        Order order = getOrder(orderId);
        paymentPort.refundPayment(orderId);
        return orderRepository.save(order.withPaymentStatus(PaymentStatus.REFUNDED).withUpdatedAt(Instant.now()));
    }

    private Order getOrder(String orderId) {
        return queryOrderUseCase.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));
    }
}
