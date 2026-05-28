package com.carbro.admin.domain.model;

import lombok.*;
import java.time.Instant;

@Getter @AllArgsConstructor @With
public class Promo {
    private final String id;
    private final String code;
    private final PromoType type;
    private final double value;       // percentage (0-100) or fixed AMD
    private final int maxUses;
    private final int usedCount;
    private final Instant expiresAt;
    private final boolean active;
}
