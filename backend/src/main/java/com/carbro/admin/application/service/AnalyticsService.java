package com.carbro.admin.application.service;

import com.carbro.admin.application.port.in.AnalyticsUseCase;
import com.carbro.admin.domain.model.Analytics;
import com.carbro.workers.application.port.out.WorkerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;

@Service @RequiredArgsConstructor
public class AnalyticsService implements AnalyticsUseCase {

    private final WorkerProfileRepository workerProfileRepository;

    @Override
    public Analytics getRevenue(String period) {
        return new Analytics(period, Map.of(
                "totalRevenue", 0,
                "orderCount", 0,
                "note", "analytics stub - full aggregation in v2"));
    }

    @Override
    public Analytics getOrderStats() {
        return new Analytics("current", Map.of("completed", 0, "cancelled", 0, "disputed", 0));
    }

    @Override
    public Analytics getTopWorkers() {
        var workers = workerProfileRepository.findAll();
        var topWorkers = workers.stream()
                .sorted(Comparator.comparingDouble(w -> -w.getRatingAverage()))
                .limit(10)
                .map(w -> Map.of("id", w.getId(), "rating", w.getRatingAverage(),
                        "jobs", w.getRatingCount()))
                .toList();
        return new Analytics("current", Map.of("workers", topWorkers));
    }

    @Override
    public Analytics getDisputeStats() {
        return new Analytics("current", Map.of("open", 0, "resolved", 0));
    }
}
