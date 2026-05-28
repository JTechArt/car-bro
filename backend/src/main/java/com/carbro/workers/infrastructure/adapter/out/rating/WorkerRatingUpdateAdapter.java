package com.carbro.workers.infrastructure.adapter.out.rating;

import com.carbro.reviews.application.port.out.RatingUpdatePort;
import com.carbro.workers.application.port.out.WorkerProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("workerRatingUpdateAdapter")
@RequiredArgsConstructor
public class WorkerRatingUpdateAdapter implements RatingUpdatePort {

    private final WorkerProfileRepository workerProfileRepository;

    @Override
    public void updateRating(String workerId, double newAverage, int newCount) {
        workerProfileRepository.findById(workerId).ifPresent(worker -> {
            workerProfileRepository.save(worker.withRatingAverage(newAverage).withRatingCount(newCount));
            log.debug("Updated worker {} rating to {:.1f} ({} reviews)", workerId, newAverage, newCount);
        });
    }
}
