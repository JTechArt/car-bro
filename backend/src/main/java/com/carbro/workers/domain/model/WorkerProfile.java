package com.carbro.workers.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.With;

@Getter
@AllArgsConstructor
@With
public class WorkerProfile {
    private final String id;
    private final String userId;
    private final WorkerStatus workerStatus;
    private final OnlineStatus onlineStatus;
    private final GeoLocation location;
    private final double ratingAverage;
    private final int ratingCount;
    private final int strikeCount;
    private final int missedRequestCount;
    private final String idPhotoUrl;
}
