package com.carbro.payments.application.port.in;

import com.carbro.payments.domain.model.PaymentMethod;
import com.carbro.payments.domain.model.PaymentProvider;

import java.util.List;

public interface PaymentMethodUseCase {
    PaymentMethod addMethod(String userId, PaymentProvider provider, String identifier);
    List<PaymentMethod> getMethods(String userId);
    void removeMethod(String methodId, String userId);
}
