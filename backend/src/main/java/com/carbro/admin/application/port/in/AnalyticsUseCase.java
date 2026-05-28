package com.carbro.admin.application.port.in;

import com.carbro.admin.domain.model.Analytics;

public interface AnalyticsUseCase {
    Analytics getRevenue(String period);   // period: "daily", "weekly", "monthly"
    Analytics getOrderStats();
    Analytics getTopWorkers();
    Analytics getDisputeStats();
}
