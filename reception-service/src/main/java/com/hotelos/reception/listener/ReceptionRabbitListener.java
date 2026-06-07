package com.hotelos.reception.listener;

import com.hotelos.reception.config.RabbitMQConfig;
import com.hotelos.reception.service.ReceptionService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ReceptionRabbitListener {

    private final ReceptionService receptionService;

    public ReceptionRabbitListener(ReceptionService receptionService) {
        this.receptionService = receptionService;
    }

    @RabbitListener(queues = RabbitMQConfig.RECEPTION_HOUSEKEEPING_QUEUE)
    public void receiveHousekeepingUpdate(Map<String, Object> message) {
        try {
            receptionService.handleHousekeepingUpdate(message);
        } catch (Exception e) {
            System.err.println("Error processing housekeeping update: " + e.getMessage());
        }
    }

    @RabbitListener(queues = RabbitMQConfig.RECEPTION_ORDERS_QUEUE)
    public void receiveRoomServiceUpdate(Map<String, Object> message) {
        try {
            receptionService.handleRoomServiceUpdate(message);
        } catch (Exception e) {
            System.err.println("Error processing room service update: " + e.getMessage());
        }
    }

    @RabbitListener(queues = RabbitMQConfig.RECEPTION_MAINTENANCE_QUEUE)
    public void receiveMaintenanceUpdate(Map<String, Object> message) {
        try {
            receptionService.handleMaintenanceUpdate(message);
        } catch (Exception e) {
            System.err.println("Error processing maintenance update: " + e.getMessage());
        }
    }

    // Keep dashboard updated on events created externally (e.g. if reported/created directly by their microservices)
    @RabbitListener(queues = RabbitMQConfig.MAINTENANCE_ISSUES_QUEUE)
    public void receiveMaintenanceReported(Map<String, Object> message) {
        try {
            receptionService.handleMaintenanceReported(message);
        } catch (Exception e) {
            // Ignore if queue does not exist yet during initial startup
        }
    }

    @RabbitListener(queues = RabbitMQConfig.ROOMSERVICE_ORDERS_QUEUE)
    public void receiveOrderCreated(Map<String, Object> message) {
        try {
            receptionService.handleOrderCreated(message);
        } catch (Exception e) {
            // Ignore if queue does not exist yet during initial startup
        }
    }
}
