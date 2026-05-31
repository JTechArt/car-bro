package com.carbro.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Configuration
@Profile("local")
public class LocalUsersConfig {

    private Map<String, LocalUserEntry> byPhone;

    @PostConstruct
    void load() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        List<LocalUserEntry> entries = mapper.readValue(
                new ClassPathResource("local-users.json").getInputStream(),
                new TypeReference<>() {}
        );
        byPhone = entries.stream().collect(Collectors.toMap(LocalUserEntry::getPhone, Function.identity()));
        log.info("[LocalUsers] Loaded {} predefined test users", byPhone.size());
    }

    public List<LocalUserEntry> all() {
        return List.copyOf(byPhone.values());
    }

    public Optional<LocalUserEntry> findByPhone(String phone) {
        return Optional.ofNullable(byPhone.get(phone));
    }

    public Optional<String> otpForPhone(String phone) {
        return findByPhone(phone).map(LocalUserEntry::getOtp);
    }
}
