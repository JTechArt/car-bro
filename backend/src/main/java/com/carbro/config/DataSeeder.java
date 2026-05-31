package com.carbro.config;

import com.carbro.auth.application.port.out.UserRepository;
import com.carbro.auth.domain.model.Role;
import com.carbro.auth.domain.model.User;
import com.carbro.workers.application.port.out.WorkerProfileRepository;
import com.carbro.workers.domain.model.GeoLocation;
import com.carbro.workers.domain.model.OnlineStatus;
import com.carbro.workers.domain.model.WorkerProfile;
import com.carbro.workers.domain.model.WorkerStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Slf4j
@Configuration
@Profile("local")
@RequiredArgsConstructor
public class DataSeeder {

    private final UserRepository userRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final LocalUsersConfig localUsersConfig;

    @Bean
    ApplicationRunner seedTestUsers() {
        return args -> {
            for (LocalUserEntry entry : localUsersConfig.all()) {
                User user = upsertUser(entry);
                if (Role.WORKER == Role.valueOf(entry.getRole())) {
                    upsertWorkerProfile(user);
                }
            }
            log.info("[Seeder] Done seeding {} test users from local-users.json", localUsersConfig.all().size());
        };
    }

    private User upsertUser(LocalUserEntry entry) {
        return userRepository.findByPhone(entry.getPhone()).orElseGet(() -> {
            User created = userRepository.save(new User(
                    null, entry.fullName(), entry.getPhone(),
                    Role.valueOf(entry.getRole()), null, 0.0, 0, "ACTIVE"
            ));
            log.info("[Seeder] Created {} user: {} ({})", entry.getRole(), entry.fullName(), entry.getPhone());
            return created;
        });
    }

    private void upsertWorkerProfile(User user) {
        if (workerProfileRepository.findByUserId(user.getId()).isPresent()) return;
        workerProfileRepository.save(new WorkerProfile(
                null, user.getId(), WorkerStatus.ACTIVE, OnlineStatus.OFFLINE,
                new GeoLocation(40.1872, 44.5152), // Yerevan
                0.0, 0, 0, 0, null
        ));
        log.info("[Seeder] Created worker profile for {}", user.getPhone());
    }
}
