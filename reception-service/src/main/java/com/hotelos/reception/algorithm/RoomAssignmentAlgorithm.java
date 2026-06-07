package com.hotelos.reception.algorithm;

import com.hotelos.reception.model.Room;
import com.hotelos.reception.model.RoomStatus;
import com.hotelos.reception.model.RoomType;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Component
public class RoomAssignmentAlgorithm {


    public Optional<Room> assignRoom(List<Room> rooms, RoomType requestedType, Integer preferredFloor) {
        
        // Step 1: Find available rooms & Filter CLEAN status rooms only (LO1 Requirement)
        List<Room> cleanRooms = rooms.stream()
                .filter(room -> room.getStatus() == RoomStatus.CLEAN)
                .collect(Collectors.toList());

        // Step 2: Match requested room type
        List<Room> typeMatchingRooms = cleanRooms.stream()
                .filter(room -> room.getType() == requestedType)
                .collect(Collectors.toList());

        if (typeMatchingRooms.isEmpty()) {
            return Optional.empty(); // Return empty if no clean rooms of requested type exist
        }

        // Step 3: Filter by guest preferred floor (Secondary criteria)
        List<Room> finalCandidates = typeMatchingRooms;
        if (preferredFloor != null) {
            List<Room> floorMatchingRooms = typeMatchingRooms.stream()
                    .filter(room -> room.getFloor() == preferredFloor)
                    .collect(Collectors.toList());

            // If clean rooms exist on the preferred floor, limit candidates to that floor.
            // Otherwise, ignore floor preference and fallback to all matching type rooms.
            if (!floorMatchingRooms.isEmpty()) {
                finalCandidates = floorMatchingRooms;
            }
        }

        // Step 4: Prefer room vacant for the longest time (Longest Clean tie-breaker)
        // We find the room with the minimum/oldest 'lastCleanedAt' timestamp.
        return finalCandidates.stream()
                .min(Comparator.comparing(Room::getLastCleanedAt, Comparator.nullsLast(Comparator.naturalOrder())));
    }
}
