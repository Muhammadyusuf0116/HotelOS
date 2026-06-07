package com.hotelos.maintenance.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceIssue {
    private String issueId;
    private int roomId;
    private String description;
    private String priority; // CRITICAL, HIGH, NORMAL, LOW
    private String status;   // REPORTED, ASSIGNED, RESOLVED
    private String technician;
    private LocalDateTime createdAt = LocalDateTime.now();

    public int getPriorityWeight() {
        if (priority == null) return 0;
        switch (priority.toUpperCase()) {
            case "CRITICAL": return 4;
            case "HIGH": return 3;
            case "NORMAL": return 2;
            case "LOW": return 1;
            default: return 0;
        }
    }
}
