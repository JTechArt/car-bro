package com.carbro.orders.infrastructure.adapter.out.payment;

import com.carbro.orders.application.port.out.PaymentPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
public class StubPaymentAdapter implements PaymentPort {

    @Override
    public void authorizePayment(String orderId, BigDecimal amount) {
        log.info("[STUB PAYMENT] Authorized {} AMD for order {}", amount, orderId);
    }

    @Override
    public void capturePayment(String orderId) {
        log.info("[STUB PAYMENT] Captured payment for order {}", orderId);
    }

    @Override
    public void refundPayment(String orderId) {
        log.info("[STUB PAYMENT] Refunded payment for order {}", orderId);
    }
}
