package com.carbro.orders.application.service;

import com.carbro.orders.application.port.out.WorkerNotificationPort;
import com.carbro.orders.domain.model.OrderLocation;
import com.carbro.workers.application.port.out.NearbyWorkerQuery;
import com.carbro.workers.domain.model.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AutoAssignServiceTest {

    @Mock private NearbyWorkerQuery nearbyWorkerQuery;
    @Mock private WorkerNotificationPort workerNotificationPort;
    private AutoAssignService autoAssignService;

    @BeforeEach
    void setUp() {
        autoAssignService = new AutoAssignService(nearbyWorkerQuery, workerNotificationPort, 2, 5.0);
    }

    @Test
    void attemptAutoAssign_withNearbyWorker_shouldNotifyNearest() {
        WorkerProfile nearest = new WorkerProfile("wp-1", "u1", WorkerStatus.ACTIVE,
                OnlineStatus.ONLINE, new GeoLocation(40.18, 44.51), 4.8, 50, 0, 0, null);
        when(nearbyWorkerQuery.findNearbyOnlineWorkers(40.18, 44.51, 5.0))
                .thenReturn(List.of(nearest));

        boolean result = autoAssignService.attemptAutoAssign("ord-1",
                new OrderLocation("addr", 40.18, 44.51), List.of());

        assertThat(result).isTrue();
        verify(workerNotificationPort).notifyWorker("wp-1", "ord-1");
    }

    @Test
    void attemptAutoAssign_withNoNearbyWorkers_shouldReturnFalse() {
        when(nearbyWorkerQuery.findNearbyOnlineWorkers(anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(List.of());

        boolean result = autoAssignService.attemptAutoAssign("ord-1",
                new OrderLocation("addr", 40.18, 44.51), List.of());

        assertThat(result).isFalse();
        verify(workerNotificationPort, never()).notifyWorker(any(), any());
    }

    @Test
    void attemptAutoAssign_selectsNearestWorker_whenMultipleAvailable() {
        // near worker first (as nearbyWorkerQuery contract guarantees nearest-first)
        WorkerProfile nearWorker = new WorkerProfile("wp-near", "u1", WorkerStatus.ACTIVE,
                OnlineStatus.ONLINE, new GeoLocation(40.18, 44.51), 4.5, 20, 0, 0, null);
        WorkerProfile farWorker = new WorkerProfile("wp-far", "u2", WorkerStatus.ACTIVE,
                OnlineStatus.ONLINE, new GeoLocation(40.25, 44.60), 4.8, 50, 0, 0, null);
        when(nearbyWorkerQuery.findNearbyOnlineWorkers(anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(List.of(nearWorker, farWorker)); // near first per contract

        boolean result = autoAssignService.attemptAutoAssign("ord-1",
                new OrderLocation("addr", 40.18, 44.51), List.of());

        assertThat(result).isTrue();
        verify(workerNotificationPort).notifyWorker("wp-near", "ord-1");
        verify(workerNotificationPort, never()).notifyWorker("wp-far", "ord-1");
    }

    @Test
    void attemptAutoAssign_excludesAlreadyTriedWorkers() {
        WorkerProfile w1 = new WorkerProfile("wp-1", "u1", WorkerStatus.ACTIVE,
                OnlineStatus.ONLINE, new GeoLocation(40.18, 44.51), 4.8, 50, 0, 0, null);
        WorkerProfile w2 = new WorkerProfile("wp-2", "u2", WorkerStatus.ACTIVE,
                OnlineStatus.ONLINE, new GeoLocation(40.19, 44.52), 4.5, 30, 0, 0, null);
        when(nearbyWorkerQuery.findNearbyOnlineWorkers(anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(List.of(w1, w2));

        boolean result = autoAssignService.attemptAutoAssign("ord-1",
                new OrderLocation("addr", 40.18, 44.51), List.of("wp-1"));

        assertThat(result).isTrue();
        verify(workerNotificationPort).notifyWorker("wp-2", "ord-1");
        verify(workerNotificationPort, never()).notifyWorker("wp-1", "ord-1");
    }
}
