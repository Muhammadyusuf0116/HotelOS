package com.hotelos.reception.algorithm;

import com.hotelos.reception.model.CheckInRequest;
import com.hotelos.reception.model.Room;
import com.hotelos.reception.model.RoomStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class RoomAllocationAlgorithm {


    public Optional<Room> allocateRoom(List<Room> allRooms, CheckInRequest request) {
        // Step 1: Filter by matching Type and Clean Status
        List<Room> candidates = allRooms.stream()
                .filter(room -> room.getType() == request.getRoomType())
                .filter(room -> room.getStatus() == RoomStatus.CLEAN)
                .collect(Collectors.toList());

        if (candidates.isEmpty()) {
            return Optional.empty(); // TS-07: Graceful return if no matching clean rooms
        }

        // Step 2: Apply Floor Preference
        if (request.getFloorPreference() != null) {
            List<Room> floorFiltered = candidates.stream()
                    .filter(room -> room.getFloor() == request.getFloorPreference())
                    .collect(Collectors.toList());
            
            // If rooms exist on preferred floor, we restrict candidates to that floor.
            // Otherwise, we fallback to all original candidates (as per TS-01).
            if (!floorFiltered.isEmpty()) {
                candidates = floorFiltered;
            }
        }

        // Step 3: Apply Proximity Preference (near lift)
        if (request.isNearLiftPreferred()) {
            List<Room> liftFiltered = candidates.stream()
                    .filter(Room::isNearLift)
                    .collect(Collectors.toList());
            if (!liftFiltered.isEmpty()) {
                candidates = liftFiltered;
            }
        }

        // Step 4: Longest Clean (Oldest lastCleanedAt timestamp first)
        // Sort ascending by lastCleanedAt. If null, treat it as very old.
        return candidates.stream()
                .min((r1, r2) -> {
                    if (r1.getLastCleanedAt() == null) return -1;
                    if (r2.getLastCleanedAt() == null) return 1;
                    return r1.getLastCleanedAt().compareTo(r2.getLastCleanedAt());
                });
    }
}
