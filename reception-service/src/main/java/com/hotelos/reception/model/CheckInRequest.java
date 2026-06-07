package com.hotelos.reception.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckInRequest {
    private String guestName;
    private String passportNumber;
    private RoomType roomType;
    private Integer floorPreference;
    private boolean nearLiftPreferred;
    private int plannedNights;
}
// Abstraction is demonstrated by hiding the allocation logic behind the RoomAllocationAlgorithm.
