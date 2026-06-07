package com.hotelos.housekeeping.controller;

import com.hotelos.housekeeping.model.MessageResponse;
import com.hotelos.housekeeping.service.HousekeepingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/housekeeping")
@CrossOrigin(origins = "*")
public class HousekeepingController {

    private final HousekeepingService housekeepingService;

    public HousekeepingController(HousekeepingService housekeepingService) {
        this.housekeepingService = housekeepingService;
    }

    @PostMapping("/start-cleaning/{roomId}")
    public ResponseEntity<MessageResponse> startCleaning(@PathVariable int roomId) {
        housekeepingService.startCleaning(roomId);
        return ResponseEntity.ok(new MessageResponse("Room cleaning started."));
    }

    @PostMapping("/finish-cleaning/{roomId}")
    public ResponseEntity<MessageResponse> finishCleaning(@PathVariable int roomId) {
        housekeepingService.finishCleaning(roomId);
        return ResponseEntity.ok(new MessageResponse("Room cleaning finished."));
    }
}
