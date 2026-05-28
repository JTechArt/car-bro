package com.carbro.auth.application.port.in;

import com.carbro.auth.domain.model.TokenPair;

public interface RefreshTokenUseCase {
    TokenPair refreshToken(String refreshToken);
}
