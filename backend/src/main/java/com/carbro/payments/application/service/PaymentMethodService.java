package com.carbro.payments.application.service;

import com.carbro.payments.application.port.in.PaymentMethodUseCase;
import com.carbro.payments.application.port.out.PaymentMethodRepository;
import com.carbro.payments.domain.model.PaymentMethod;
import com.carbro.payments.domain.model.PaymentProvider;
import com.carbro.shared.domain.exception.ForbiddenException;
import com.carbro.shared.domain.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentMethodService implements PaymentMethodUseCase {

    private final PaymentMethodRepository paymentMethodRepository;

    @Override
    public PaymentMethod addMethod(String userId, PaymentProvider provider, String identifier) {
        // Mask identifier — keep last 4 chars
        String masked = identifier.length() > 4
                ? "****" + identifier.substring(identifier.length() - 4)
                : identifier;
        boolean isFirst = paymentMethodRepository.findByUserId(userId).isEmpty();
        PaymentMethod method = new PaymentMethod(null, userId, provider, masked, isFirst);
        return paymentMethodRepository.save(method);
    }

    @Override
    public List<PaymentMethod> getMethods(String userId) {
        return paymentMethodRepository.findByUserId(userId);
    }

    @Override
    public void removeMethod(String methodId, String userId) {
        PaymentMethod method = paymentMethodRepository.findById(methodId)
                .orElseThrow(() -> new NotFoundException("Payment method not found: " + methodId));
        if (!method.getUserId().equals(userId)) {
            throw new ForbiddenException("Cannot remove another user's payment method");
        }
        paymentMethodRepository.deleteById(methodId);
    }
}
