package com.hotelos.housekeeping.listener;

import com.hotelos.housekeeping.config.RabbitMQConfig;
import com.hotelos.housekeeping.service.HousekeepingService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class HousekeepingRabbitListener {

    private final HousekeepingService housekeepingService;

    public HousekeepingRabbitListener(HousekeepingService housekeepingService) {
        this.housekeepingService = housekeepingService;
    }

    @RabbitListener(queues = RabbitMQConfig.HOUSEKEEPING_VACATED_QUEUE)
    public void receiveVacatedRoom(Map<String, Object> message) {
        try {
            int roomId = (int) message.get("roomId");
            String guestName = (String) message.get("guestName");
            housekeepingService.registerVacatedRoom(roomId, guestName);
        } catch (Exception e) {
            System.err.println("Housekeeping listener error: " + e.getMessage());
        }
    }
}
