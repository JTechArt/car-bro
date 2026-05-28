package com.carbro.services.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.With;
import java.math.BigDecimal;

@Getter @AllArgsConstructor @With
public class CarWashService {
    private final String id;
    private final String name;
    private final String description;
    private final ServiceType type;
    private final BigDecimal price;
    private final String currency;
    private final int durationMinutes;
    private final int displayOrder;
    private final boolean active;
}
