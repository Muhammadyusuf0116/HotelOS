package com.hotelos.housekeeping.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "cleaning_tasks")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CleaningTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long roomId;

    @Enumerated(EnumType.STRING)
    private RoomCleaningStatus status; // DIRTY, CLEANING, CLEAN

    private String priority; // NORMAL, HIGH

    @ManyToOne
    @JoinColumn(name = "housekeeper_id")
    private Housekeeper assignedHousekeeper;
}
