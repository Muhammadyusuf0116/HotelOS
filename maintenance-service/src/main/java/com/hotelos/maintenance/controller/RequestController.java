package com.hotelos.maintenance.controller;

import com.hotelos.maintenance.model.MaintenanceRequest;
import com.hotelos.maintenance.service.MaintenanceService;
import com.hotelos.maintenance.service.PriorityQueueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance")
@Tag(name = "Maintenance Service API", description = "Endpoints for reporting and managing rooms repair requests")
public class RequestController {

    private final MaintenanceService maintenanceService;
    private final PriorityQueueService priorityQueueService;

    public RequestController(MaintenanceService maintenanceService,
                             PriorityQueueService priorityQueueService) {
        this.maintenanceService = maintenanceService;
        this.priorityQueueService = priorityQueueService;
    }

    @PostMapping("/request")
    @Operation(summary = "Report Maintenance Issue", description = "Registers a new room maintenance issue and adds it to the Priority Queue")
    public ResponseEntity<MaintenanceRequest> reportIssue(@RequestBody MaintenanceRequest request) {
        MaintenanceRequest reported = maintenanceService.reportIssue(request);
        return ResponseEntity.ok(reported);
    }

    @GetMapping("/requests/queue")
    @Operation(summary = "Get Pending Issues Queue", description = "Returns active reported issues sorted by BTEC Priority Queue algorithm")
    public ResponseEntity<List<MaintenanceRequest>> getQueue() {
        return ResponseEntity.ok(priorityQueueService.getSortedQueue());
    }
}
