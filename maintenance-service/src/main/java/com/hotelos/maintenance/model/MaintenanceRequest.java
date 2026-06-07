package com.hotelos.maintenance.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "maintenance_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long roomId;

    private String description;

    @Enumerated(EnumType.STRING)
    private PriorityLevel priority; // CRITICAL, HIGH, NORMAL, LOW

    private String status; // REPORTED, ASSIGNED, RESOLVED

    @ManyToOne
    @JoinColumn(name = "technician_id")
    private Technician assignedTechnician;

    @Embedded
    private Resolution resolution;

    private LocalDateTime createdAt = LocalDateTime.now();

    public int getPriorityWeight() {
        if (priority == null) return 0;
        return switch (priority) {
            case CRITICAL -> 4;
            case HIGH -> 3;
            case NORMAL -> 2;
            case LOW -> 1;
        };
    }
}
