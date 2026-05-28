package com.carbro.admin.application.service;

import com.carbro.notifications.application.port.in.SendNotificationUseCase;
import com.carbro.notifications.domain.model.NotificationType;
import com.carbro.shared.domain.exception.NotFoundException;
import com.carbro.workers.application.port.out.WorkerProfileRepository;
import com.carbro.workers.domain.model.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminWorkerServiceTest {

    @Mock WorkerProfileRepository repo;
    @Mock SendNotificationUseCase notificationService;
    AdminWorkerService service;

    @BeforeEach
    void setUp() {
        service = new AdminWorkerService(repo, notificationService);
    }

    @Test
    void approveWorker_setsStatusActiveAndSendsNotification() {
        WorkerProfile pending = new WorkerProfile("wp-1", "user-1", WorkerStatus.PENDING_APPROVAL,
                OnlineStatus.OFFLINE, new GeoLocation(0, 0), 0.0, 0, 0, 0, null);
        when(repo.findById("wp-1")).thenReturn(Optional.of(pending));
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(notificationService.sendNotification(any(), any(), any(), any(), any())).thenReturn(null);

        WorkerProfile result = service.approveWorker("wp-1");

        assertThat(result.getWorkerStatus()).isEqualTo(WorkerStatus.ACTIVE);
        verify(notificationService).sendNotification(eq("user-1"), eq(NotificationType.WORKER_APPROVED),
                any(), any(), any());
    }

    @Test
    void rejectWorker_setsStatusRejectedAndSendsNotification() {
        WorkerProfile pending = new WorkerProfile("wp-1", "user-1", WorkerStatus.PENDING_APPROVAL,
                OnlineStatus.OFFLINE, new GeoLocation(0, 0), 0.0, 0, 0, 0, null);
        when(repo.findById("wp-1")).thenReturn(Optional.of(pending));
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(notificationService.sendNotification(any(), any(), any(), any(), any())).thenReturn(null);

        WorkerProfile result = service.rejectWorker("wp-1", "Failed background check");

        assertThat(result.getWorkerStatus()).isEqualTo(WorkerStatus.REJECTED);
        verify(notificationService).sendNotification(eq("user-1"), eq(NotificationType.WORKER_REJECTED),
                any(), any(), any());
    }

    @Test
    void suspendWorker_setsStatusSuspendedAndOffline() {
        WorkerProfile active = new WorkerProfile("wp-1", "user-1", WorkerStatus.ACTIVE,
                OnlineStatus.ONLINE, new GeoLocation(0, 0), 4.5, 10, 2, 0, null);
        when(repo.findById("wp-1")).thenReturn(Optional.of(active));
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(notificationService.sendNotification(any(), any(), any(), any(), any())).thenReturn(null);

        WorkerProfile result = service.suspendWorker("wp-1");

        assertThat(result.getWorkerStatus()).isEqualTo(WorkerStatus.SUSPENDED);
        assertThat(result.getOnlineStatus()).isEqualTo(OnlineStatus.OFFLINE);
        verify(notificationService).sendNotification(eq("user-1"), eq(NotificationType.WORKER_SUSPENDED),
                any(), any(), any());
    }

    @Test
    void clearStrikes_resetsStrikeCountToZero() {
        WorkerProfile worker = new WorkerProfile("wp-1", "user-1", WorkerStatus.ACTIVE,
                OnlineStatus.ONLINE, new GeoLocation(0, 0), 4.0, 10, 3, 0, null);
        when(repo.findById("wp-1")).thenReturn(Optional.of(worker));
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        WorkerProfile result = service.clearStrikes("wp-1");

        assertThat(result.getStrikeCount()).isEqualTo(0);
    }

    @Test
    void approveWorker_throwsNotFoundException_whenWorkerNotFound() {
        when(repo.findById("nonexistent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.approveWorker("nonexistent"))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void listWorkers_withStatusFilter_returnsOnlyMatchingWorkers() {
        WorkerProfile active = new WorkerProfile("wp-1", "u1", WorkerStatus.ACTIVE,
                OnlineStatus.ONLINE, new GeoLocation(0, 0), 4.5, 10, 0, 0, null);
        WorkerProfile pending = new WorkerProfile("wp-2", "u2", WorkerStatus.PENDING_APPROVAL,
                OnlineStatus.OFFLINE, new GeoLocation(0, 0), 0.0, 0, 0, 0, null);
        when(repo.findAll()).thenReturn(List.of(active, pending));

        List<WorkerProfile> result = service.listWorkers("ACTIVE");
        assertThat(result).hasSize(1).extracting(WorkerProfile::getWorkerStatus).containsOnly(WorkerStatus.ACTIVE);
    }
}
