package com.carbro.admin.application.port.in;

import com.carbro.admin.domain.model.Promo;
import java.util.List;

public interface PromoUseCase {
    Promo create(Promo promo);
    List<Promo> list();
    Promo deactivate(String id);
    // Returns the discount amount in AMD, or 0 if code is invalid/expired/exhausted
    double applyPromo(String code, double orderTotal);
}
