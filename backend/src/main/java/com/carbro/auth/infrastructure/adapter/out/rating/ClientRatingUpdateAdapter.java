package com.carbro.auth.infrastructure.adapter.out.rating;

import com.carbro.auth.application.port.out.UserRepository;
import com.carbro.reviews.application.port.out.RatingUpdatePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("clientRatingUpdateAdapter")
@RequiredArgsConstructor
public class ClientRatingUpdateAdapter implements RatingUpdatePort {

    private final UserRepository userRepository;

    @Override
    public void updateRating(String clientId, double newAverage, int newCount) {
        userRepository.findById(clientId).ifPresent(user -> {
            userRepository.save(user.withRatingAverage(newAverage).withRatingCount(newCount));
            log.debug("Updated client {} rating to {:.1f} ({} reviews)", clientId, newAverage, newCount);
        });
    }
}
