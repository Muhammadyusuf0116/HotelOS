package com.hotelos.gateway.model;

public record RoomUtilizationResponse(
    int totalRooms,
    int occupiedRooms,
    int cleanRooms,
    int dirtyRooms,
    int maintenanceRooms,
    String utilizationRate
) {}
