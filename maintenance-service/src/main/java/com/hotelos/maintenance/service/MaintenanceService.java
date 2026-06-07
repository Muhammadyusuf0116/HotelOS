package com.hotelos.maintenance.service;

import com.hotelos.maintenance.config.RabbitMQConfig;
import com.hotelos.maintenance.model.*;
import com.hotelos.maintenance.repository.RequestRepository;
import com.hotelos.maintenance.repository.TechnicianRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class MaintenanceService {

    private final RequestRepository requestRepository;
    private final TechnicianRepository technicianRepository;
    private final TechnicianAssigner technicianAssigner;
    private final RabbitTemplate rabbitTemplate;

    public MaintenanceService(RequestRepository requestRepository,
                              TechnicianRepository technicianRepository,
                              TechnicianAssigner technicianAssigner,
                              RabbitTemplate rabbitTemplate) {
        this.requestRepository = requestRepository;
        this.technicianRepository = technicianRepository;
        this.technicianAssigner = technicianAssigner;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional
    public MaintenanceRequest reportIssue(MaintenanceRequest request) {
        request.setStatus("REPORTED");
        request.setCreatedAt(LocalDateTime.now());
        MaintenanceRequest saved = requestRepository.save(request);
        
        // Try auto-assignment
        technicianAssigner.assignPendingRequests();

        return saved;
    }

    @Transactional
    public void resolveIssue(Long requestId, String details) {
        MaintenanceRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found with ID: " + requestId));

        if ("RESOLVED".equalsIgnoreCase(request.getStatus())) {
            return;
        }

        // Set resolution details
        String resolvedBy = request.getAssignedTechnician() != null ? request.getAssignedTechnician().getName() : "General Staff";
        request.setResolution(new Resolution(LocalDateTime.now(), resolvedBy, details));
        request.setStatus("RESOLVED");

        // Release the technician
        Technician tech = request.getAssignedTechnician();
        if (tech != null) {
            tech.setAvailable(true);
            technicianRepository.save(tech);
        }

        requestRepository.save(request);

        // Publish event to RabbitMQ broker (LO2 Event-Driven)
        publishResolvedEvent(request.getRoomId());

        // Check queue for other requests
        technicianAssigner.assignPendingRequests();
    }

    private void publishResolvedEvent(Long roomId) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("roomId", roomId);
        payload.put("status", "CLEAN"); // Set status back to clean after resolution
        payload.put("timestamp", System.currentTimeMillis());

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                "room.status.changed",
                payload
        );
        System.out.println("MaintenanceService: Published maintenance.resolved event for Room ID: " + roomId);
    }

    @Transactional
    public void registerNewIssue(MaintenanceIssue issue) {
        MaintenanceRequest req = new MaintenanceRequest();
        req.setRoomId((long) issue.getRoomId());
        req.setDescription(issue.getDescription());
        req.setPriority(PriorityLevel.valueOf(issue.getPriority().toUpperCase()));
        req.setStatus("REPORTED");
        req.setCreatedAt(issue.getCreatedAt());
        requestRepository.save(req);
        
        // Try auto-assignment
        technicianAssigner.assignPendingRequests();
    }

    @Transactional
    public void assignTechnician(String issueId, String technicianName) {
        Long id;
        if (issueId.startsWith("MNT-")) {
            id = Long.parseLong(issueId.substring(4));
        } else {
            id = Long.parseLong(issueId);
        }
        
        MaintenanceRequest request = requestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Request not found with ID: " + issueId));
                
        Technician tech = technicianRepository.findByName(technicianName)
                .orElseThrow(() -> new IllegalArgumentException("Technician not found: " + technicianName));
                
        if (!tech.isAvailable()) {
            throw new IllegalArgumentException("Technician " + technicianName + " is not available.");
        }
        
        tech.setAvailable(false);
        technicianRepository.save(tech);
        
        request.setAssignedTechnician(tech);
        request.setStatus("ASSIGNED");
        requestRepository.save(request);
        
        System.out.println("MaintenanceService: Manually assigned " + technicianName + " to Request ID: " + id);
    }

    @Transactional
    public void resolveIssue(String issueId) {
        Long id;
        if (issueId.startsWith("MNT-")) {
            id = Long.parseLong(issueId.substring(4));
        } else {
            id = Long.parseLong(issueId);
        }
        resolveIssue(id, "Resolved by maintenance staff.");
    }
}
