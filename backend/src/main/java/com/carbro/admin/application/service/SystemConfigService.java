package com.carbro.admin.application.service;

import com.carbro.admin.application.port.in.SystemConfigUseCase;
import com.carbro.admin.application.port.out.SystemConfigRepository;
import com.carbro.admin.domain.model.SystemConfig;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j @Service @RequiredArgsConstructor
public class SystemConfigService implements SystemConfigUseCase {

    private final SystemConfigRepository configRepository;
    private final Map<String, String> cache = new ConcurrentHashMap<>();

    private static final Map<String, String> DEFAULTS = Map.of(
            "auto_offline_threshold", "2",
            "broadcast_radius_km", "5",
            "dispute_window_hours", "48",
            "payout_percentage", "80",
            "review_window_hours", "24",
            "strike_threshold", "3",
            "auto_assign_max_attempts", "2",
            "auto_assign_radius_km", "5"
    );

    @PostConstruct
    public void loadCache() {
        cache.putAll(DEFAULTS);
        configRepository.findAll().forEach(c -> cache.put(c.key(), c.value()));
        log.info("System config loaded: {} entries", cache.size());
    }

    @Override
    public Map<String, String> getAll() {
        return Collections.unmodifiableMap(cache);
    }

    @Override
    public SystemConfig update(String key, String value) {
        SystemConfig config = new SystemConfig(key, value, "");
        SystemConfig saved = configRepository.save(config);
        cache.put(key, value);
        log.info("Config updated: {} = {}", key, value);
        return saved;
    }

    @Override
    public int getInt(String key, int defaultValue) {
        String val = cache.get(key);
        if (val == null) return defaultValue;
        try { return Integer.parseInt(val); }
        catch (NumberFormatException e) { return defaultValue; }
    }

    @Override
    public String getString(String key, String defaultValue) {
        return cache.getOrDefault(key, defaultValue);
    }
}
