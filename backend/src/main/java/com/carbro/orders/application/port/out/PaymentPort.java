package com.carbro.orders.application.port.out;

import java.math.BigDecimal;

public interface PaymentPort {
    void authorizePayment(String orderId, BigDecimal amount);
    void capturePayment(String orderId);
    void refundPayment(String orderId);
}
