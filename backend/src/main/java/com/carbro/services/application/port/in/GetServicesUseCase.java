package com.carbro.services.application.port.in;

import com.carbro.services.domain.model.CarWashService;
import java.util.List;

public interface GetServicesUseCase {
    List<CarWashService> getActiveServices();
}
