package com.hotelos.gateway.model;

public record OccupancyReportResponse(
    int[] weeklyOccupancy,
    double averageNightsStayed,
    String peakDay
) {}
