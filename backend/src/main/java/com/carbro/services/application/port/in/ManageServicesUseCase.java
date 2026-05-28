package com.carbro.services.application.port.in;

import com.carbro.services.domain.model.CarWashService;
import java.util.List;

public interface ManageServicesUseCase {
    List<CarWashService> getAllServices();
    CarWashService createService(CarWashService service);
    CarWashService updateService(String id, CarWashService service);
    void deleteService(String id);
}
