package com.carbro.services.application.service;

import com.carbro.services.application.port.in.GetServicesUseCase;
import com.carbro.services.application.port.in.ManageServicesUseCase;
import com.carbro.services.application.port.out.ServiceRepository;
import com.carbro.services.domain.model.CarWashService;
import com.carbro.shared.domain.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service @RequiredArgsConstructor
public class ServiceCatalogService implements GetServicesUseCase, ManageServicesUseCase {
    private final ServiceRepository serviceRepository;

    @Override
    public List<CarWashService> getActiveServices() {
        return serviceRepository.findByIsActiveTrue();
    }

    @Override
    public List<CarWashService> getAllServices() {
        return serviceRepository.findAll();
    }

    @Override
    public CarWashService createService(CarWashService service) {
        return serviceRepository.save(service);
    }

    @Override
    public CarWashService updateService(String id, CarWashService updated) {
        CarWashService existing = serviceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Service not found: " + id));
        CarWashService toSave = new CarWashService(existing.getId(), updated.getName(),
                updated.getDescription(), updated.getType(), updated.getPrice(),
                updated.getCurrency(), updated.getDurationMinutes(), updated.getDisplayOrder(),
                updated.isActive());
        return serviceRepository.save(toSave);
    }

    @Override
    public void deleteService(String id) {
        CarWashService existing = serviceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Service not found: " + id));
        serviceRepository.save(existing.withActive(false));
    }
}
