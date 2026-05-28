package com.carbro.reviews.application.port.out;

/**
 * Port for updating a user's rating average after a new review is submitted.
 * Implementations are provided by the workers and auth modules.
 */
public interface RatingUpdatePort {
    /**
     * @param revieweeId the ID of the entity whose rating should be updated (worker profile ID or user ID)
     * @param newAverage the newly computed rating average
     * @param newCount   the total number of reviews
     */
    void updateRating(String revieweeId, double newAverage, int newCount);
}
