package com.carbro.orders.application.port.in;

import com.carbro.orders.domain.model.AssignmentMode;
import com.carbro.orders.domain.model.Order;
import com.carbro.orders.domain.model.OrderLocation;

import java.math.BigDecimal;
import java.util.List;

public interface CreateOrderUseCase {
    Order createOrder(String clientId, String serviceId, List<String> addOnIds,
                      OrderLocation location, AssignmentMode assignmentMode,
                      BigDecimal totalPrice, String promoCode);
}
