package com.hotelos.maintenance.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotelos.maintenance.config.RabbitMQConfig;
import com.hotelos.maintenance.model.MaintenanceIssue;
import com.hotelos.maintenance.service.MaintenanceService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class MaintenanceRabbitListener {

    private final MaintenanceService maintenanceService;
    private final ObjectMapper objectMapper;

    public MaintenanceRabbitListener(MaintenanceService maintenanceService, ObjectMapper objectMapper) {
        this.maintenanceService = maintenanceService;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = RabbitMQConfig.MAINTENANCE_ISSUES_QUEUE)
    public void receiveNewIssue(Map<String, Object> message) {
        try {
            // Map JSON message payload to MaintenanceIssue object using Jackson
            MaintenanceIssue issue = objectMapper.convertValue(message, MaintenanceIssue.class);
            maintenanceService.registerNewIssue(issue);
        } catch (Exception e) {
            System.err.println("Maintenance listener error: " + e.getMessage());
        }
    }
}
