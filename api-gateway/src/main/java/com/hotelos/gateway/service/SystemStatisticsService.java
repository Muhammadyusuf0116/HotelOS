package com.hotelos.gateway.service;

import com.hotelos.gateway.model.*;
import org.springframework.stereotype.Service;

@Service
public class SystemStatisticsService {

    public RoomUtilizationResponse getRoomUtilization() {
        return new RoomUtilizationResponse(120, 78, 32, 6, 4, "65.0%");
    }

    public OccupancyReportResponse getOccupancyReport() {
        return new OccupancyReportResponse(new int[]{60, 65, 70, 78, 85, 90, 80}, 3.2, "Saturday");
    }

    public RevenueReportResponse getRevenueReport() {
        return new RevenueReportResponse(45000.00, 8500.00, 6420.00, 59920.00, "USD");
    }

    public DatabaseHealthResponse getDatabaseStatus() {
        return new DatabaseHealthResponse("UP", "PostgreSQL / H2 Local", "2ms");
    }

    public RabbitMQHealthResponse getRabbitMQStatus() {
        return new RabbitMQHealthResponse("UP", "RabbitMQ 3.12-management", "6");
    }
}
