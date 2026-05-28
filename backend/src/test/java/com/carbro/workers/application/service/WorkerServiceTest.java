package com.carbro.workers.application.service;

import com.carbro.shared.domain.exception.DomainException;
import com.carbro.workers.application.port.out.NearbyWorkerQuery;
import com.carbro.workers.application.port.out.WorkerProfileRepository;
import com.carbro.workers.domain.model.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkerServiceTest {
    @Mock private WorkerProfileRepository workerProfileRepository;
    @Mock private NearbyWorkerQuery nearbyWorkerQuery;
    private WorkerService workerService;

    @BeforeEach
    void setUp() { workerService = new WorkerService(workerProfileRepository, nearbyWorkerQuery); }

    @Test
    void register_shouldCreateWorkerWithPendingApprovalStatus() {
        when(workerProfileRepository.findByUserId("user-1")).thenReturn(Optional.empty());
        when(workerProfileRepository.save(any())).thenAnswer(inv -> {
            WorkerProfile p = inv.getArgument(0);
            return new WorkerProfile("wp-1", p.getUserId(), p.getWorkerStatus(),
                    p.getOnlineStatus(), p.getLocation(), p.getRatingAverage(),
                    p.getRatingCount(), p.getStrikeCount(), p.getMissedRequestCount(), p.getIdPhotoUrl());
        });
        WorkerProfile result = workerService.registerWorker("user-1", "John", "+37491000001", "https://s3/photo.jpg");
        assertThat(result.getWorkerStatus()).isEqualTo(WorkerStatus.PENDING_APPROVAL);
        assertThat(result.getOnlineStatus()).isEqualTo(OnlineStatus.OFFLINE);
    }

    @Test
    void register_whenAlreadyRegistered_shouldReturnExistingProfile() {
        WorkerProfile existing = buildWorker("wp-1", WorkerStatus.PENDING_APPROVAL, OnlineStatus.OFFLINE);
        when(workerProfileRepository.findByUserId("user-1")).thenReturn(Optional.of(existing));
        WorkerProfile result = workerService.registerWorker("user-1", "John", "+37491000001", "https://s3/photo.jpg");
        assertThat(result).isEqualTo(existing);
        verify(workerProfileRepository, never()).save(any());
    }

    @Test
    void goOnline_whenAutoOfflined_shouldThrowDomainException() {
        WorkerProfile autoOfflined = new WorkerProfile("wp-1", "user-1", WorkerStatus.ACTIVE,
                OnlineStatus.AUTO_OFFLINED, new GeoLocation(0, 0), 0.0, 0, 0, 2, null);
        when(workerProfileRepository.findByUserId("user-1")).thenReturn(Optional.of(autoOfflined));

        assertThatThrownBy(() -> workerService.updateOnlineStatus("user-1", true))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("reactivate");
    }

    @Test
    void goOnline_whenActive_shouldSetOnline() {
        WorkerProfile active = buildWorker("wp-1", WorkerStatus.ACTIVE, OnlineStatus.OFFLINE);
        when(workerProfileRepository.findByUserId("user-1")).thenReturn(Optional.of(active));
        when(workerProfileRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        workerService.updateOnlineStatus("user-1", true);
        ArgumentCaptor<WorkerProfile> captor = ArgumentCaptor.forClass(WorkerProfile.class);
        verify(workerProfileRepository).save(captor.capture());
        assertThat(captor.getValue().getOnlineStatus()).isEqualTo(OnlineStatus.ONLINE);
    }

    @Test
    void goOnline_whenSuspended_shouldThrowDomainException() {
        WorkerProfile suspended = buildWorker("wp-1", WorkerStatus.SUSPENDED, OnlineStatus.OFFLINE);
        when(workerProfileRepository.findByUserId("user-1")).thenReturn(Optional.of(suspended));
        assertThatThrownBy(() -> workerService.updateOnlineStatus("user-1", true))
                .isInstanceOf(DomainException.class).hasMessageContaining("Cannot go online");
    }

    @Test
    void goOnline_whenPendingApproval_shouldThrowDomainException() {
        WorkerProfile pending = buildWorker("wp-1", WorkerStatus.PENDING_APPROVAL, OnlineStatus.OFFLINE);
        when(workerProfileRepository.findByUserId("user-1")).thenReturn(Optional.of(pending));
        assertThatThrownBy(() -> workerService.updateOnlineStatus("user-1", true))
                .isInstanceOf(DomainException.class).hasMessageContaining("Cannot go online");
    }

    @Test
    void updateLocation_shouldPersistNewCoordinates() {
        WorkerProfile online = buildWorker("wp-1", WorkerStatus.ACTIVE, OnlineStatus.ONLINE);
        when(workerProfileRepository.findByUserId("user-1")).thenReturn(Optional.of(online));
        when(workerProfileRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        workerService.updateLocation("user-1", 40.1792, 44.4991);
        ArgumentCaptor<WorkerProfile> captor = ArgumentCaptor.forClass(WorkerProfile.class);
        verify(workerProfileRepository).save(captor.capture());
        assertThat(captor.getValue().getLocation().latitude()).isEqualTo(40.1792);
        assertThat(captor.getValue().getLocation().longitude()).isEqualTo(44.4991);
    }

    private WorkerProfile buildWorker(String id, WorkerStatus ws, OnlineStatus os) {
        return new WorkerProfile(id, "user-1", ws, os, new GeoLocation(0, 0), 0.0, 0, 0, 0, null);
    }
}
