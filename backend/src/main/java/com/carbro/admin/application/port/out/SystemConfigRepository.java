package com.carbro.admin.application.port.out;

import com.carbro.admin.domain.model.SystemConfig;
import java.util.List;
import java.util.Optional;

public interface SystemConfigRepository {
    SystemConfig save(SystemConfig config);
    Optional<SystemConfig> findByKey(String key);
    List<SystemConfig> findAll();
}
