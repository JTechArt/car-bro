package com.carbro.admin.application.port.out;

import com.carbro.admin.domain.model.Promo;
import java.util.List;
import java.util.Optional;

public interface PromoRepository {
    Promo save(Promo promo);
    Optional<Promo> findById(String id);
    Optional<Promo> findByCode(String code);
    List<Promo> findAll();
}
