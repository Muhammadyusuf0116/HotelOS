package com.hotelos.roomservice.controller;

import com.hotelos.roomservice.model.*;
import com.hotelos.roomservice.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/roomservice")
@Tag(name = "Room Service API")
public class StatusController {

    private final OrderService orderService;

    public StatusController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PutMapping("/order/{id}/status")
    @Operation(summary = "Update Order Status", description = "Updates order status (PREPARING, DELIVERING, DELIVERED) and triggers billing events")
    public ResponseEntity<?> updateStatus(@PathVariable("id") Long orderId, @RequestBody UpdateOrderStatusRequest request) {
        String statusStr = request.getStatus();
        if (statusStr == null) {
            return ResponseEntity.badRequest().body(new MessageResponse("Status parameter is required."));
        }

        try {
            OrderStatus status = OrderStatus.valueOf(statusStr.toUpperCase());
            Order updated = orderService.updateStatus(orderId, status);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
