package com.hotelos.housekeeping.service;

import com.hotelos.housekeeping.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class HousekeepingService {

    private final RabbitTemplate rabbitTemplate;
    
    // Tracks current cleaning states locally in Housekeeping Service (Data Structure)
    private final ConcurrentHashMap<Integer, String> cleaningRegistry = new ConcurrentHashMap<>();

    public HousekeepingService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void registerVacatedRoom(int roomId, String guestName) {
        cleaningRegistry.put(roomId, "DIRTY");
        System.out.println("Room " + roomId + " added to cleaning queue after guest " + guestName + " vacated.");
    }

    public void startCleaning(int roomId) {
        cleaningRegistry.put(roomId, "CLEANING");
        publishStatus(roomId, "CLEANING");
    }

    public void finishCleaning(int roomId) {
        cleaningRegistry.remove(roomId); // Completed cleaning, remove from active tracking
        publishStatus(roomId, "CLEAN");
    }

    private void publishStatus(int roomId, String status) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("roomId", roomId);
        payload.put("status", status);
        
        // Publish to exchange with routing key e.g. room.status.cleaning or room.status.clean
        String routingKey = "room.status." + status.toLowerCase();
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, routingKey, payload);
        System.out.println("Published: " + routingKey + " -> " + payload);
    }
}
