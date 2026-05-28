package com.carbro.services.infrastructure.adapter.out.persistence;

import com.carbro.services.domain.model.CarWashService;
import com.carbro.services.domain.model.ServiceType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor
@Document(collection = "services")
public class ServiceDocument {
    @Id private String id;
    private String name;
    private String description;
    private ServiceType type;
    private BigDecimal price;
    private String currency;
    private int durationMinutes;
    private int displayOrder;
    private boolean active;

    public static ServiceDocument fromDomain(CarWashService s) {
        return new ServiceDocument(s.getId(), s.getName(), s.getDescription(), s.getType(),
                s.getPrice(), s.getCurrency(), s.getDurationMinutes(), s.getDisplayOrder(), s.isActive());
    }

    public CarWashService toDomain() {
        return new CarWashService(id, name, description, type, price, currency, durationMinutes, displayOrder, active);
    }
}
