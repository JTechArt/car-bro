package com.carbro.payments.infrastructure.adapter.out.persistence;

import com.carbro.payments.domain.model.PaymentMethod;
import com.carbro.payments.domain.model.PaymentProvider;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "payment_methods")
public class PaymentMethodDocument {
    @Id private String id;
    @Indexed private String userId;
    private PaymentProvider provider;
    private String maskedIdentifier;
    private boolean isDefault;

    public static PaymentMethodDocument fromDomain(PaymentMethod m) {
        return new PaymentMethodDocument(m.getId(), m.getUserId(), m.getProvider(),
                m.getMaskedIdentifier(), m.isDefault());
    }

    public PaymentMethod toDomain() {
        return new PaymentMethod(id, userId, provider, maskedIdentifier, isDefault);
    }
}
