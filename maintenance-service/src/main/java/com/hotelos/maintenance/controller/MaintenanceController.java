package com.hotelos.maintenance.controller;

import com.hotelos.maintenance.model.AssignTechnicianRequest;
import com.hotelos.maintenance.model.MessageResponse;
import com.hotelos.maintenance.service.MaintenanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/maintenance")
@CrossOrigin(origins = "*")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    public MaintenanceController(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    @PostMapping("/assign")
    public ResponseEntity<MessageResponse> assignTechnician(@RequestBody AssignTechnicianRequest request) {
        try {
            maintenanceService.assignTechnician(request.getIssueId(), request.getTechnician());
            return ResponseEntity.ok(new MessageResponse("Technician assigned successfully."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/resolve/{issueId}")
    public ResponseEntity<MessageResponse> resolveIssue(@PathVariable String issueId) {
        try {
            maintenanceService.resolveIssue(issueId);
            return ResponseEntity.ok(new MessageResponse("Issue marked as resolved."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
