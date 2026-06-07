package com.hotelos.maintenance.model;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Resolution {
    private LocalDateTime resolvedAt;
    private String resolvedBy;
    private String details;
}
