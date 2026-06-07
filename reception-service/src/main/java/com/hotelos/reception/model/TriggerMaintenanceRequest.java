package com.hotelos.reception.model;

import lombok.Data;

@Data
public class TriggerMaintenanceRequest {
    private Long roomId;
    private String description;
    private String priority;
}
