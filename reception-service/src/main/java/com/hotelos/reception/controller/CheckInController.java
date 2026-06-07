package com.hotelos.reception.controller;

import com.hotelos.reception.model.Booking;
import com.hotelos.reception.model.RoomType;
import com.hotelos.reception.service.ReceptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reception")
@Tag(name = "Reception Service")
public class CheckInController {

    private final ReceptionService receptionService;

    public CheckInController(ReceptionService receptionService) {
        this.receptionService = receptionService;
    }

    @PostMapping("/checkin")
    @Operation(
            summary = "Check In Guest",
            description = "Assigns a room using the Room Assignment Algorithm"
    )
    public ResponseEntity<Booking> checkIn(@RequestBody CheckInDto request) {
        Booking booking = receptionService.checkIn(
                request.getGuestName(),
                request.getPassportNumber(),
                request.getRoomType(),
                request.getFloorPref(),
                request.getNights()
        );
        return ResponseEntity.ok(booking);
    }

    @Data
    public static class CheckInDto {
        private String guestName;
        private String passportNumber;
        private RoomType roomType;
        private Integer floorPref;
        private int nights;
    }
}
