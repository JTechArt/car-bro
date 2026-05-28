package com.carbro.workers.application.service;

import com.carbro.shared.domain.exception.DomainException;
import com.carbro.workers.application.port.out.WorkerProfileRepository;
import com.carbro.workers.domain.model.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AutoOfflineServiceTest {
    @Mock private WorkerProfileRepository workerProfileRepository;
    private AutoOfflineService autoOfflineService;

    @BeforeEach
    void setUp() { autoOfflineService = new AutoOfflineService(workerProfileRepository, 2); }

    @Test
    void incrementMissed_belowThreshold_shouldIncrementOnly() {
        WorkerProfile worker = buildWorker("wp-1", OnlineStatus.ONLINE, 0);
        when(workerProfileRepository.findById("wp-1")).thenReturn(Optional.of(worker));
        when(workerProfileRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        autoOfflineService.incrementMissedCount("wp-1");
        ArgumentCaptor<WorkerProfile> captor = ArgumentCaptor.forClass(WorkerProfile.class);
        verify(workerProfileRepository).save(captor.capture());
        assertThat(captor.getValue().getMissedRequestCount()).isEqualTo(1);
        assertThat(captor.getValue().getOnlineStatus()).isEqualTo(OnlineStatus.ONLINE);
    }

    @Test
    void incrementMissed_atThreshold_shouldAutoOffline() {
        WorkerProfile worker = buildWorker("wp-1", OnlineStatus.ONLINE, 1);
        when(workerProfileRepository.findById("wp-1")).thenReturn(Optional.of(worker));
        when(workerProfileRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        autoOfflineService.incrementMissedCount("wp-1");
        ArgumentCaptor<WorkerProfile> captor = ArgumentCaptor.forClass(WorkerProfile.class);
        verify(workerProfileRepository).save(captor.capture());
        assertThat(captor.getValue().getOnlineStatus()).isEqualTo(OnlineStatus.AUTO_OFFLINED);
    }

    @Test
    void reactivate_shouldResetMissedCountAndSetOnline() {
        WorkerProfile worker = buildWorker("wp-1", OnlineStatus.AUTO_OFFLINED, 2);
        when(workerProfileRepository.findByUserId("user-1")).thenReturn(Optional.of(worker));
        when(workerProfileRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        autoOfflineService.reactivate("user-1");
        ArgumentCaptor<WorkerProfile> captor = ArgumentCaptor.forClass(WorkerProfile.class);
        verify(workerProfileRepository).save(captor.capture());
        assertThat(captor.getValue().getMissedRequestCount()).isEqualTo(0);
        assertThat(captor.getValue().getOnlineStatus()).isEqualTo(OnlineStatus.ONLINE);
    }

    @Test
    void reactivate_whenSuspended_shouldThrowDomainException() {
        WorkerProfile suspended = new WorkerProfile("wp-1", "user-1", WorkerStatus.SUSPENDED,
                OnlineStatus.AUTO_OFFLINED, new GeoLocation(0, 0), 0.0, 0, 0, 2, null);
        when(workerProfileRepository.findByUserId("user-1")).thenReturn(Optional.of(suspended));

        assertThatThrownBy(() -> autoOfflineService.reactivate("user-1"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("SUSPENDED");
    }

    private WorkerProfile buildWorker(String id, OnlineStatus os, int missed) {
        return new WorkerProfile(id, "user-1", WorkerStatus.ACTIVE, os, new GeoLocation(0, 0), 0.0, 0, 0, missed, null);
    }
}
