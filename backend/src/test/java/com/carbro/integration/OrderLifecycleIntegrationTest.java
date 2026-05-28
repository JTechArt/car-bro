package com.carbro.integration;

import com.carbro.admin.application.service.AdminWorkerService;
import com.carbro.orders.application.service.OrderService;
import com.carbro.orders.domain.model.*;
import com.carbro.reviews.application.service.ReviewService;
import com.carbro.reviews.domain.model.ReviewDirection;
import com.carbro.workers.application.service.WorkerService;
import com.carbro.workers.domain.model.WorkerStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class OrderLifecycleIntegrationTest {

    @Autowired WorkerService workerService;
    @Autowired AdminWorkerService adminWorkerService;
    @Autowired OrderService orderService;
    @Autowired ReviewService reviewService;

    @Test
    void fullOrderLifecycle_fromRegistrationToReview() {
        // Register worker directly via WorkerService
        var workerProfile = workerService.registerWorker(
                "test-user-id-" + System.nanoTime(), "Test Worker", "+37491222001", "https://s3/id.jpg");
        assertThat(workerProfile.getWorkerStatus()).isEqualTo(WorkerStatus.PENDING_APPROVAL);

        // Admin approves worker
        var approvedWorker = adminWorkerService.approveWorker(workerProfile.getId());
        assertThat(approvedWorker.getWorkerStatus()).isEqualTo(WorkerStatus.ACTIVE);

        // Create an order
        String clientId = "test-client-id-" + System.nanoTime();
        Order order = orderService.createOrder(
                clientId,
                "test-service-id",
                List.of(),
                new OrderLocation("Test St, Yerevan", 40.1872, 44.5152),
                AssignmentMode.AUTO,
                new BigDecimal("3500"),
                null
        );
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.AUTHORIZED);

        // Assign worker
        Order assigned = orderService.assignWorker(order.getId(), approvedWorker.getId());
        assertThat(assigned.getStatus()).isEqualTo(OrderStatus.ASSIGNED);
        assertThat(assigned.getWorkerId()).isEqualTo(approvedWorker.getId());

        // Progress through lifecycle
        orderService.updateStatus(order.getId(), OrderStatus.EN_ROUTE);
        orderService.updateStatus(order.getId(), OrderStatus.IN_PROGRESS);

        // Upload evidence
        Order withEvidence = orderService.addEvidence(order.getId(), "https://s3/evidence.jpg");
        assertThat(withEvidence.getCompletionEvidenceUrls()).hasSize(1);

        // Complete order
        Order completed = orderService.completeOrder(order.getId());
        assertThat(completed.getStatus()).isEqualTo(OrderStatus.COMPLETED);
        assertThat(completed.getPaymentStatus()).isEqualTo(PaymentStatus.CAPTURED);

        // Submit reviews (both directions)
        var clientReview = reviewService.submitReview(order.getId(), clientId,
                approvedWorker.getId(), ReviewDirection.CLIENT_TO_WORKER, 5, "Excellent work!");
        assertThat(clientReview.getRating()).isEqualTo(5);

        var workerReview = reviewService.submitReview(order.getId(), workerProfile.getUserId(),
                clientId, ReviewDirection.WORKER_TO_CLIENT, 4, "Good client");
        assertThat(workerReview.getRating()).isEqualTo(4);
    }
}
