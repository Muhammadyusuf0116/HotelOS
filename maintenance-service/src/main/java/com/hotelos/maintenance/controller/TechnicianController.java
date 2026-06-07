package com.hotelos.maintenance.controller;

import com.hotelos.maintenance.model.Technician;
import com.hotelos.maintenance.service.TechnicianAssigner;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance")
@Tag(name = "Maintenance Service API")
public class TechnicianController {

    private final TechnicianAssigner technicianAssigner;

    public TechnicianController(TechnicianAssigner technicianAssigner) {
        this.technicianAssigner = technicianAssigner;
    }

    @GetMapping("/technicians")
    @Operation(summary = "Get Technicians List", description = "Retrieves status of all hotel technicians")
    public ResponseEntity<List<Technician>> getTechnicians() {
        return ResponseEntity.ok(technicianAssigner.getAllTechnicians());
    }
}
