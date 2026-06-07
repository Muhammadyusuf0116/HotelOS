package com.hotelos.housekeeping.controller;

import com.hotelos.housekeeping.model.*;
import com.hotelos.housekeeping.repository.CleaningTaskRepository;
import com.hotelos.housekeeping.service.StatusUpdaterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/housekeeping")
@Tag(name = "Housekeeping Service API")
public class RoomStatusController {

    private final CleaningTaskRepository taskRepository;
    private final StatusUpdaterService statusUpdaterService;

    public RoomStatusController(CleaningTaskRepository taskRepository,
                                StatusUpdaterService statusUpdaterService) {
        this.taskRepository = taskRepository;
        this.statusUpdaterService = statusUpdaterService;
    }

    @PutMapping("/room/{id}/status")
    @Operation(summary = "Update Room Cleaning Status", description = "Updates a room's cleaning task status to CLEANING or CLEAN")
    public ResponseEntity<MessageResponse> updateRoomStatus(@PathVariable("id") Long roomId, @RequestBody UpdateRoomStatusRequest request) {
        String statusStr = request.getStatus();
        if (statusStr == null) {
            return ResponseEntity.badRequest().body(new MessageResponse("Status parameter is required."));
        }

        try {
            RoomCleaningStatus targetStatus = RoomCleaningStatus.valueOf(statusStr.toUpperCase());
            CleaningTask task = taskRepository.findByRoomIdAndStatusNot(roomId, RoomCleaningStatus.CLEAN)
                    .orElseThrow(() -> new IllegalArgumentException("No active cleaning task found for Room ID: " + roomId));

            if (targetStatus == RoomCleaningStatus.CLEANING) {
                statusUpdaterService.startCleaning(task.getId());
            } else if (targetStatus == RoomCleaningStatus.CLEAN) {
                statusUpdaterService.finishCleaning(task.getId());
            }

            return ResponseEntity.ok(new MessageResponse("Room status updated to " + targetStatus));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
