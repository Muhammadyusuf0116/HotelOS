package com.hotelos.reception.controller;

import com.hotelos.reception.config.RabbitMQConfig;
import com.hotelos.reception.model.*;
import com.hotelos.reception.service.ReceptionService;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/reception")
@CrossOrigin(origins = "*")
public class ReceptionController {

    private final ReceptionService receptionService;
    private final RabbitTemplate rabbitTemplate;

    public ReceptionController(ReceptionService receptionService, RabbitTemplate rabbitTemplate) {
        this.receptionService = receptionService;
        this.rabbitTemplate = rabbitTemplate;
    }



    @PostMapping("/check-in")
    public ResponseEntity<?> checkIn(@RequestBody CheckInRequest request) {
        Optional<Room> roomOpt = receptionService.checkIn(request);
        if (roomOpt.isPresent()) {
            return ResponseEntity.ok(roomOpt.get());
        } else {
            // TS-07: Return clear error message if fully booked
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new MessageResponse("Requested room type is not available."));
        }
    }

    @PostMapping("/check-out/{roomId}")
    public ResponseEntity<?> checkOut(@PathVariable Long roomId) {
        try {
            Bill bill = receptionService.checkOut(roomId);
            return ResponseEntity.ok(bill);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new MessageResponse(e.getMessage()));
        }
    }

    // Trigger Room Service order from UI via Broker (simulates restaurant terminal)
    @PostMapping("/trigger-order")
    public ResponseEntity<?> triggerOrder(@RequestBody TriggerOrderRequest request) {
        // Validation (Security Check)
        if (request.getRoomId() == null || request.getItems() == null || request.getItems().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new MessageResponse("Invalid order payload."));
        }

        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        Map<String, Object> payload = new HashMap<>();
        payload.put("roomId", request.getRoomId());
        payload.put("items", request.getItems());
        payload.put("orderId", orderId);
        payload.put("status", "RECEIVED");
        
        // Publish order.created to RabbitMQ broker
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, "order.created", payload);

        // Force broadcast update
        receptionService.handleOrderCreated(payload);

        return ResponseEntity.ok(new OrderTriggerResponse(orderId, "Order published to broker."));
    }

    // Trigger Maintenance report from UI via Broker (simulates room phone/panel)
    @PostMapping("/trigger-maintenance")
    public ResponseEntity<?> triggerMaintenance(@RequestBody TriggerMaintenanceRequest request) {
        // Validation (Security Check)
        if (request.getRoomId() == null || request.getDescription() == null || request.getPriority() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new MessageResponse("Invalid maintenance payload."));
        }

        String issueId = "MNT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        Map<String, Object> payload = new HashMap<>();
        payload.put("roomId", request.getRoomId());
        payload.put("description", request.getDescription());
        payload.put("priority", request.getPriority());
        payload.put("issueId", issueId);
        payload.put("status", "REPORTED");
        
        // Publish maintenance.reported to RabbitMQ broker
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, "maintenance.reported", payload);

        // Force broadcast update
        receptionService.handleMaintenanceReported(payload);

        return ResponseEntity.ok(new MaintenanceTriggerResponse(issueId, "Maintenance issue published to broker."));
    }

    // Security: Handle internal exceptions gracefully (No raw stack trace shown to the client)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<MessageResponse> handleAllExceptions(Exception ex) {
        System.err.println("Uncaught exception: " + ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new MessageResponse("An unexpected error occurred. Please check input parameters."));
    }
}
// Encapsulation is demonstrated by keeping endpoints and data mutation strictly controlled inside this class.
