package com.carbro.services.infrastructure.adapter.out.persistence;

import com.carbro.services.application.port.out.ServiceRepository;
import com.carbro.services.domain.model.CarWashService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository @RequiredArgsConstructor
public class MongoServiceRepository implements ServiceRepository {
    private final MongoTemplate mongoTemplate;

    @Override
    public CarWashService save(CarWashService service) {
        return mongoTemplate.save(ServiceDocument.fromDomain(service)).toDomain();
    }

    @Override
    public Optional<CarWashService> findById(String id) {
        return Optional.ofNullable(mongoTemplate.findById(id, ServiceDocument.class))
                .map(ServiceDocument::toDomain);
    }

    @Override
    public List<CarWashService> findAll() {
        return mongoTemplate.findAll(ServiceDocument.class).stream()
                .map(ServiceDocument::toDomain)
                .sorted(Comparator.comparingInt(CarWashService::getDisplayOrder))
                .collect(Collectors.toList());
    }

    @Override
    public List<CarWashService> findByIsActiveTrue() {
        Query query = Query.query(Criteria.where("active").is(true));
        return mongoTemplate.find(query, ServiceDocument.class).stream()
                .map(ServiceDocument::toDomain)
                .sorted(Comparator.comparingInt(CarWashService::getDisplayOrder))
                .collect(Collectors.toList());
    }
}
