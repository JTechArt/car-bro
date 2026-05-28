package com.carbro.admin.infrastructure.adapter.in;

import com.carbro.admin.application.port.in.PromoUseCase;
import com.carbro.admin.domain.model.Promo;
import com.carbro.shared.infrastructure.web.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/promos")
@RequiredArgsConstructor
public class AdminPromoController {

    private final PromoUseCase promoUseCase;

    @PostMapping
    public ResponseEntity<ApiResponse<Promo>> create(@RequestBody Promo promo) {
        return ResponseEntity.ok(ApiResponse.ok(promoUseCase.create(promo)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Promo>>> list() {
        return ResponseEntity.ok(ApiResponse.ok(promoUseCase.list()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Promo>> deactivate(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(promoUseCase.deactivate(id)));
    }
}
