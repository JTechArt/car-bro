package com.carbro.payments.application.service;

import com.carbro.payments.application.port.out.PaymentMethodRepository;
import com.carbro.payments.domain.model.PaymentMethod;
import com.carbro.payments.domain.model.PaymentProvider;
import com.carbro.shared.domain.exception.ForbiddenException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentMethodServiceTest {

    @Mock
    PaymentMethodRepository repo;

    PaymentMethodService service;

    @BeforeEach
    void setUp() {
        service = new PaymentMethodService(repo);
    }

    @Test
    void addMethod_masksIdentifier() {
        when(repo.findByUserId("user-1")).thenReturn(List.of());
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        PaymentMethod result = service.addMethod("user-1", PaymentProvider.IDRAM, "+37491000001");

        assertThat(result.getMaskedIdentifier()).startsWith("****");
        assertThat(result.isDefault()).isTrue(); // first method = default
    }

    @Test
    void addMethod_notFirstMethod_isNotDefault() {
        PaymentMethod existing = new PaymentMethod("m1", "user-1", PaymentProvider.TELCELL, "****0001", true);
        when(repo.findByUserId("user-1")).thenReturn(List.of(existing));
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        PaymentMethod result = service.addMethod("user-1", PaymentProvider.IDRAM, "+37491000002");

        assertThat(result.isDefault()).isFalse();
    }

    @Test
    void removeMethod_byOwner_succeeds() {
        PaymentMethod method = new PaymentMethod("m1", "user-1", PaymentProvider.TELCELL, "****001", true);
        when(repo.findById("m1")).thenReturn(Optional.of(method));

        assertThatNoException().isThrownBy(() -> service.removeMethod("m1", "user-1"));
        verify(repo).deleteById("m1");
    }

    @Test
    void removeMethod_byOtherUser_throwsForbiddenException() {
        PaymentMethod method = new PaymentMethod("m1", "user-1", PaymentProvider.TELCELL, "****001", true);
        when(repo.findById("m1")).thenReturn(Optional.of(method));

        assertThatThrownBy(() -> service.removeMethod("m1", "other-user"))
                .isInstanceOf(ForbiddenException.class);
    }
}
