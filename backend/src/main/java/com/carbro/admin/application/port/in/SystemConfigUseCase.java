package com.carbro.admin.application.port.in;

import com.carbro.admin.domain.model.SystemConfig;
import java.util.Map;

public interface SystemConfigUseCase {
    Map<String, String> getAll();
    SystemConfig update(String key, String value);
    int getInt(String key, int defaultValue);
    String getString(String key, String defaultValue);
}
