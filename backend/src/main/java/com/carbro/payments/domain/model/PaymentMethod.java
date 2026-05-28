package com.carbro.payments.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.With;

@Getter
@AllArgsConstructor
@With
public class PaymentMethod {
    private final String id;
    private final String userId;
    private final PaymentProvider provider;
    private final String maskedIdentifier;   // e.g., last 4 digits or phone number last 3 digits
    private final boolean isDefault;
}
