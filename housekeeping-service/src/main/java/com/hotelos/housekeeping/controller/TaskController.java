package com.hotelos.housekeeping.controller;

import com.hotelos.housekeeping.model.CleaningTask;
import com.hotelos.housekeeping.model.MessageResponse;
import com.hotelos.housekeeping.service.CleaningQueueService;
import com.hotelos.housekeeping.service.TaskAssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/housekeeping")
@Tag(name = "Housekeeping Service API", description = "Endpoints for viewing and assigning cleaning tasks")
public class TaskController {

    private final CleaningQueueService queueService;
    private final TaskAssignmentService assignmentService;

    public TaskController(CleaningQueueService queueService, TaskAssignmentService assignmentService) {
        this.queueService = queueService;
        this.assignmentService = assignmentService;
    }

    @GetMapping("/tasks")
    @Operation(summary = "Get All Tasks", description = "Returns all clean, cleaning, and dirty tasks log")
    public ResponseEntity<List<CleaningTask>> getTasks() {
        return ResponseEntity.ok(queueService.getActiveTasks());
    }

    @PostMapping("/tasks/assign")
    @Operation(summary = "Assign Pending Tasks", description = "Manually triggers the FIFO housekeeper assignment")
    public ResponseEntity<MessageResponse> assignTasks() {
        assignmentService.assignPendingTasks();
        return ResponseEntity.ok(new MessageResponse("Task assignments executed."));
    }
}
