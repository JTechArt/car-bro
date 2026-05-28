package com.carbro.payments.application.port.out;

import com.carbro.payments.domain.model.PaymentMethod;

import java.util.List;
import java.util.Optional;

public interface PaymentMethodRepository {
    PaymentMethod save(PaymentMethod method);
    Optional<PaymentMethod> findById(String id);
    List<PaymentMethod> findByUserId(String userId);
    void deleteById(String id);
}
