package com.hotelos.reception.broker;

import com.hotelos.reception.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class RoomVacatedPublisher {

    private final RabbitTemplate rabbitTemplate;

    public RoomVacatedPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishRoomVacated(Long roomId) {
        Map<String, Object> message = new HashMap<>();
        message.put("roomId", roomId);
        message.put("timestamp", System.currentTimeMillis());

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                "room.vacated",
                message
        );
        System.out.println("Published room.vacated event for Room ID: " + roomId);
    }
}
// Event-Driven Programming: Publishers dispatch asynchronously to the message broker.
