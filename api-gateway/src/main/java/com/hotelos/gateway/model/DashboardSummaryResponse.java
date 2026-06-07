package com.hotelos.gateway.model;

public record DashboardSummaryResponse(
    RoomUtilizationResponse utilization,
    RevenueReportResponse revenue,
    String systemAlerts,
    int activeTechnicians,
    int activeHousekeepers
) {}
