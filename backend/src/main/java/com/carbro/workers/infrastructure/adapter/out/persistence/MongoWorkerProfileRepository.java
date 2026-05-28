package com.carbro.workers.infrastructure.adapter.out.persistence;

import com.carbro.workers.application.port.out.NearbyWorkerQuery;
import com.carbro.workers.application.port.out.WorkerProfileRepository;
import com.carbro.workers.domain.model.OnlineStatus;
import com.carbro.workers.domain.model.WorkerProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.NearQuery;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class MongoWorkerProfileRepository implements WorkerProfileRepository, NearbyWorkerQuery {

    private final MongoTemplate mongoTemplate;

    @Override
    public WorkerProfile save(WorkerProfile profile) {
        return mongoTemplate.save(WorkerProfileDocument.fromDomain(profile)).toDomain();
    }

    @Override
    public Optional<WorkerProfile> findById(String id) {
        return Optional.ofNullable(mongoTemplate.findById(id, WorkerProfileDocument.class))
                .map(WorkerProfileDocument::toDomain);
    }

    @Override
    public Optional<WorkerProfile> findByUserId(String userId) {
        Query query = Query.query(Criteria.where("userId").is(userId));
        return Optional.ofNullable(mongoTemplate.findOne(query, WorkerProfileDocument.class))
                .map(WorkerProfileDocument::toDomain);
    }

    @Override
    public List<WorkerProfile> findAll() {
        return mongoTemplate.findAll(WorkerProfileDocument.class).stream()
                .map(WorkerProfileDocument::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<WorkerProfile> findNearbyOnlineWorkers(double latitude, double longitude, double radiusKm) {
        NearQuery nearQuery = NearQuery.near(new Point(longitude, latitude), Metrics.KILOMETERS)
                .maxDistance(radiusKm)
                .query(Query.query(Criteria.where("onlineStatus").is(OnlineStatus.ONLINE.name())));
        return mongoTemplate.geoNear(nearQuery, WorkerProfileDocument.class)
                .getContent().stream()
                .map(geoResult -> geoResult.getContent().toDomain())
                .collect(Collectors.toList());
    }
}
