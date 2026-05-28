package com.carbro.auth.application.port.out;

import com.carbro.auth.domain.model.User;

import java.util.Optional;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(String id);
    Optional<User> findByPhone(String phone);
}
