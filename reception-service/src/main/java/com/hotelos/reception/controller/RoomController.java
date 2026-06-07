package com.hotelos.reception.controller;

import com.hotelos.reception.model.Booking;
import com.hotelos.reception.model.Room;
import com.hotelos.reception.service.ReceptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reception")
@Tag(name = "Reception Service")
public class RoomController {

    private final ReceptionService receptionService;

    public RoomController(ReceptionService receptionService) {
        this.receptionService = receptionService;
    }

    @GetMapping("/rooms")
    @Operation(summary = "Get All Rooms", description = "Retrieves the status of all hotel rooms")
    public ResponseEntity<List<Room>> getRooms() {
        return ResponseEntity.ok(receptionService.getRooms());
    }

    @GetMapping("/bookings")
    @Operation(summary = "Get All Bookings", description = "Retrieves active and completed guest bookings")
    public ResponseEntity<List<Booking>> getBookings() {
        return ResponseEntity.ok(receptionService.getBookings());
    }
}
