package com.carbro.admin.application.service;

import com.carbro.admin.application.port.in.PromoUseCase;
import com.carbro.admin.application.port.out.PromoRepository;
import com.carbro.admin.domain.model.Promo;
import com.carbro.admin.domain.model.PromoType;
import com.carbro.shared.domain.exception.DomainException;
import com.carbro.shared.domain.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.List;

@Service @RequiredArgsConstructor
public class PromoService implements PromoUseCase {

    private final PromoRepository promoRepository;

    @Override
    public Promo create(Promo promo) {
        promoRepository.findByCode(promo.getCode()).ifPresent(existing -> {
            throw new DomainException("Promo code already exists: " + promo.getCode());
        });
        return promoRepository.save(promo);
    }

    @Override
    public List<Promo> list() {
        return promoRepository.findAll();
    }

    @Override
    public Promo deactivate(String id) {
        Promo promo = promoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Promo not found: " + id));
        return promoRepository.save(promo.withActive(false));
    }

    @Override
    public double applyPromo(String code, double orderTotal) {
        var promoOpt = promoRepository.findByCode(code);
        if (promoOpt.isEmpty()) return 0.0;
        Promo promo = promoOpt.get();
        if (!promo.isActive()) return 0.0;
        if (promo.getExpiresAt() != null && Instant.now().isAfter(promo.getExpiresAt())) return 0.0;
        // Use atomic increment — returns empty if maxUses exceeded
        var atomicResult = promoRepository.incrementUsedCountIfValid(promo.getId());
        if (atomicResult.isEmpty()) return 0.0;
        return promo.getType() == PromoType.PERCENT
                ? orderTotal * (promo.getValue() / 100.0)
                : promo.getValue();
    }
}
