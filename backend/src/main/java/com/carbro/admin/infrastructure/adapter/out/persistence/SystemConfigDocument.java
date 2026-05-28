package com.carbro.admin.infrastructure.adapter.out.persistence;

import com.carbro.admin.domain.model.SystemConfig;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data @NoArgsConstructor @AllArgsConstructor
@Document(collection = "system_config")
public class SystemConfigDocument {
    @Id private String id;
    @Indexed(unique = true) private String key;
    private String value;
    private String description;

    public static SystemConfigDocument fromDomain(SystemConfig c) {
        return new SystemConfigDocument(null, c.key(), c.value(), c.description());
    }

    public SystemConfig toDomain() {
        return new SystemConfig(key, value, description);
    }
}
