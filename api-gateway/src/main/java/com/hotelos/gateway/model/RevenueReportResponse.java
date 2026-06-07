package com.hotelos.gateway.model;

public record RevenueReportResponse(
    double monthlyRoomRevenue,
    double monthlyServiceRevenue,
    double monthlyVatCollected,
    double monthlyTotalRevenue,
    String currency
) {}
