package com.carbro.workers.infrastructure.adapter.out.persistence;

import com.carbro.workers.domain.model.GeoLocation;
import com.carbro.workers.domain.model.OnlineStatus;
import com.carbro.workers.domain.model.WorkerProfile;
import com.carbro.workers.domain.model.WorkerStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "worker_profiles")
public class WorkerProfileDocument {
    @Id
    private String id;
    @Indexed(unique = true)
    private String userId;
    private WorkerStatus workerStatus;
    private OnlineStatus onlineStatus;
    @GeoSpatialIndexed(type = GeoSpatialIndexType.GEO_2DSPHERE)
    private GeoJsonPoint location;
    private double ratingAverage;
    private int ratingCount;
    private int strikeCount;
    private int missedRequestCount;
    private String idPhotoUrl;

    public static WorkerProfileDocument fromDomain(WorkerProfile p) {
        GeoJsonPoint point = p.getLocation() != null
                ? new GeoJsonPoint(p.getLocation().longitude(), p.getLocation().latitude())
                : new GeoJsonPoint(0, 0);
        return new WorkerProfileDocument(p.getId(), p.getUserId(), p.getWorkerStatus(),
                p.getOnlineStatus(), point, p.getRatingAverage(), p.getRatingCount(),
                p.getStrikeCount(), p.getMissedRequestCount(), p.getIdPhotoUrl());
    }

    public WorkerProfile toDomain() {
        GeoLocation geo = location != null
                ? new GeoLocation(location.getY(), location.getX())
                : new GeoLocation(0, 0);
        return new WorkerProfile(id, userId, workerStatus, onlineStatus, geo,
                ratingAverage, ratingCount, strikeCount, missedRequestCount, idPhotoUrl);
    }
}
