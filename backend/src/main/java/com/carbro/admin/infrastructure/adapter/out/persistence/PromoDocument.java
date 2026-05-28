package com.carbro.admin.infrastructure.adapter.out.persistence;

import com.carbro.admin.domain.model.Promo;
import com.carbro.admin.domain.model.PromoType;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;

@Data @NoArgsConstructor @AllArgsConstructor
@Document(collection = "promos")
public class PromoDocument {
    @Id private String id;
    @Indexed(unique = true) private String code;
    private PromoType type;
    private double value;
    private int maxUses;
    private int usedCount;
    private Instant expiresAt;
    private boolean active;

    public static PromoDocument fromDomain(Promo p) {
        return new PromoDocument(p.getId(), p.getCode(), p.getType(), p.getValue(),
                p.getMaxUses(), p.getUsedCount(), p.getExpiresAt(), p.isActive());
    }

    public Promo toDomain() {
        return new Promo(id, code, type, value, maxUses, usedCount, expiresAt, active);
    }
}
