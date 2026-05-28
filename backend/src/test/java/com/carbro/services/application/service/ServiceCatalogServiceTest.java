package com.carbro.services.application.service;

import com.carbro.services.application.port.out.ServiceRepository;
import com.carbro.services.domain.model.CarWashService;
import com.carbro.services.domain.model.ServiceType;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServiceCatalogServiceTest {
    @Mock private ServiceRepository serviceRepository;
    private ServiceCatalogService serviceCatalogService;

    @BeforeEach
    void setUp() { serviceCatalogService = new ServiceCatalogService(serviceRepository); }

    @Test
    void getActiveServices_shouldReturnOnlyActiveServices() {
        CarWashService active = new CarWashService("s1", "Basic Wash", "desc",
                ServiceType.FIXED, new BigDecimal("3000"), "AMD", 30, 1, true);
        when(serviceRepository.findByIsActiveTrue()).thenReturn(List.of(active));
        List<CarWashService> result = serviceCatalogService.getActiveServices();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).isActive()).isTrue();
    }

    @Test
    void createService_shouldSaveAndReturnService() {
        CarWashService toCreate = new CarWashService(null, "Basic Wash", "desc",
                ServiceType.FIXED, new BigDecimal("3000"), "AMD", 30, 1, true);
        CarWashService saved = new CarWashService("s1", "Basic Wash", "desc",
                ServiceType.FIXED, new BigDecimal("3000"), "AMD", 30, 1, true);
        when(serviceRepository.save(any())).thenReturn(saved);
        CarWashService result = serviceCatalogService.createService(toCreate);
        assertThat(result.getId()).isEqualTo("s1");
        verify(serviceRepository).save(toCreate);
    }

    @Test
    void deactivateService_shouldSetInactive() {
        CarWashService active = new CarWashService("s1", "Basic Wash", "desc",
                ServiceType.FIXED, new BigDecimal("3000"), "AMD", 30, 1, true);
        when(serviceRepository.findById("s1")).thenReturn(Optional.of(active));
        when(serviceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        serviceCatalogService.deleteService("s1");
        verify(serviceRepository).save(argThat(s -> !s.isActive()));
    }
}
