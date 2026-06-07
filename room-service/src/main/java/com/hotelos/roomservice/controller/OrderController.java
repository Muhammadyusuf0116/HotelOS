package com.hotelos.roomservice.controller;

import com.hotelos.roomservice.model.Order;
import com.hotelos.roomservice.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/roomservice")
@Tag(name = "Room Service API", description = "Endpoints for creating and tracking dining orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/order")
    @Operation(summary = "Create Room Service Order", description = "Creates a new food/service order for an occupied room")
    public ResponseEntity<Order> createOrder(@RequestBody Order order) {
        Order created = orderService.createOrder(order);
        return ResponseEntity.ok(created);
    }
}
