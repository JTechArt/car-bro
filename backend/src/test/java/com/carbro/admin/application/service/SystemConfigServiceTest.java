package com.carbro.admin.application.service;

import com.carbro.admin.application.port.out.SystemConfigRepository;
import com.carbro.admin.domain.model.SystemConfig;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SystemConfigServiceTest {

    @Mock SystemConfigRepository repo;
    SystemConfigService service;

    @BeforeEach
    void setUp() {
        service = new SystemConfigService(repo);
        when(repo.findAll()).thenReturn(List.of());
        service.loadCache();
    }

    @Test
    void getInt_returnsDefaultWhenKeyMissing() {
        assertThat(service.getInt("unknown_key", 42)).isEqualTo(42);
    }

    @Test
    void getInt_returnsConfiguredValue() {
        assertThat(service.getInt("auto_offline_threshold", 99)).isEqualTo(2);
    }

    @Test
    void update_persistsAndUpdatesCache() {
        SystemConfig saved = new SystemConfig("auto_offline_threshold", "5", "");
        when(repo.save(any())).thenReturn(saved);

        service.update("auto_offline_threshold", "5");

        assertThat(service.getInt("auto_offline_threshold", 2)).isEqualTo(5);
        verify(repo).save(any());
    }

    @Test
    void getString_returnsDefaultWhenKeyMissing() {
        assertThat(service.getString("missing_key", "fallback")).isEqualTo("fallback");
    }

    @Test
    void getString_returnsConfiguredValue() {
        assertThat(service.getString("payout_percentage", "0")).isEqualTo("80");
    }

    @Test
    void getAll_containsAllDefaultKeys() {
        var all = service.getAll();
        assertThat(all).containsKey("auto_offline_threshold");
        assertThat(all).containsKey("broadcast_radius_km");
        assertThat(all).containsKey("strike_threshold");
    }
}
