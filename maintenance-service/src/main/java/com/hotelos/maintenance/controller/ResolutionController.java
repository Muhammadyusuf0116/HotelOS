package com.hotelos.maintenance.controller;

import com.hotelos.maintenance.model.MessageResponse;
import com.hotelos.maintenance.model.ResolveRequest;
import com.hotelos.maintenance.service.MaintenanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/maintenance")
@Tag(name = "Maintenance Service API")
public class ResolutionController {

    private final MaintenanceService maintenanceService;

    public ResolutionController(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    @PutMapping("/request/{id}/resolve")
    @Operation(summary = "Resolve Maintenance Request", description = "Resolves a reported request and releases the technician")
    public ResponseEntity<MessageResponse> resolveRequest(@PathVariable("id") Long requestId, @RequestBody ResolveRequest requestBody) {
        String details = requestBody.details();
        if (details == null) {
            details = "Resolved by maintenance team.";
        }
        try {
            maintenanceService.resolveIssue(requestId, details);
            return ResponseEntity.ok(new MessageResponse("Request marked as resolved successfully."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
