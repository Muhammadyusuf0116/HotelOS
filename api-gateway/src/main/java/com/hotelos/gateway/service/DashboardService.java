package com.hotelos.gateway.service;

import com.hotelos.gateway.model.DashboardSummaryResponse;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final SystemStatisticsService statisticsService;

    public DashboardService(SystemStatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    public DashboardSummaryResponse getDashboardSummary() {
        return new DashboardSummaryResponse(
            statisticsService.getRoomUtilization(),
            statisticsService.getRevenueReport(),
            "0 Active Alerts",
            3,
            5
        );
    }
}
