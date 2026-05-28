package com.carbro.services.application.port.out;

import com.carbro.services.domain.model.CarWashService;
import java.util.List;
import java.util.Optional;

public interface ServiceRepository {
    CarWashService save(CarWashService service);
    Optional<CarWashService> findById(String id);
    List<CarWashService> findAll();
    List<CarWashService> findByIsActiveTrue();
}
