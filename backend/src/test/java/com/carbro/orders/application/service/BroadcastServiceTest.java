package com.carbro.orders.application.service;

import com.carbro.orders.domain.model.AssignmentMode;
import com.carbro.orders.domain.model.Order;
import com.carbro.orders.domain.model.OrderLocation;
import com.carbro.orders.domain.model.OrderStatus;
import com.carbro.orders.domain.model.PaymentStatus;
import com.carbro.workers.application.port.out.NearbyWorkerQuery;
import com.carbro.workers.domain.model.GeoLocation;
import com.carbro.workers.domain.model.OnlineStatus;
import com.carbro.workers.domain.model.WorkerProfile;
import com.carbro.workers.domain.model.WorkerStatus;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BroadcastServiceTest {

    @Mock private SimpMessagingTemplate messagingTemplate;
    @Mock private NearbyWorkerQuery nearbyWorkerQuery;
    private BroadcastService broadcastService;

    @BeforeEach
    void setUp() {
        broadcastService = new BroadcastService(messagingTemplate, nearbyWorkerQuery, 5.0);
    }

    @Test
    void broadcast_shouldSendToAllNearbyWorkers() {
        Order order = new Order("ord-1", "client-1", null, AssignmentMode.BROADCAST,
                OrderStatus.PENDING, new OrderLocation("addr", 40.18, 44.51),
                "svc-1", List.of(), new BigDecimal("3500"), null,
                PaymentStatus.AUTHORIZED, List.of(), Instant.now(), Instant.now(), null);
        WorkerProfile w1 = new WorkerProfile("wp-1", "u1", WorkerStatus.ACTIVE,
                OnlineStatus.ONLINE, new GeoLocation(40.18, 44.51), 4.8, 50, 0, 0, null);
        WorkerProfile w2 = new WorkerProfile("wp-2", "u2", WorkerStatus.ACTIVE,
                OnlineStatus.ONLINE, new GeoLocation(40.19, 44.52), 4.5, 30, 0, 0, null);
        when(nearbyWorkerQuery.findNearbyOnlineWorkers(40.18, 44.51, 5.0))
                .thenReturn(List.of(w1, w2));

        int notified = broadcastService.broadcastOrder(order);

        assertThat(notified).isEqualTo(2);
        verify(messagingTemplate).convertAndSendToUser(eq("wp-1"), eq("/queue/requests"), any());
        verify(messagingTemplate).convertAndSendToUser(eq("wp-2"), eq("/queue/requests"), any());
    }

    @Test
    void broadcast_withNoNearbyWorkers_shouldReturnZero() {
        Order order = new Order("ord-1", "client-1", null, AssignmentMode.BROADCAST,
                OrderStatus.PENDING, new OrderLocation("addr", 40.18, 44.51),
                "svc-1", List.of(), new BigDecimal("3500"), null,
                PaymentStatus.AUTHORIZED, List.of(), Instant.now(), Instant.now(), null);
        when(nearbyWorkerQuery.findNearbyOnlineWorkers(anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(List.of());

        int notified = broadcastService.broadcastOrder(order);

        assertThat(notified).isEqualTo(0);
        verify(messagingTemplate, never()).convertAndSendToUser(any(), any(), any());
    }
}
