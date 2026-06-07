package com.hotelos.gateway.model;

public enum Role {
    ROLE_ADMIN,
    ROLE_STAFF;

    @com.fasterxml.jackson.annotation.JsonCreator
    public static Role fromString(String value) {
        if (value == null) return null;
        String normalized = value.trim().toUpperCase();
        if (normalized.equals("ADMIN") || normalized.equals("ROLE_ADMIN")) {
            return ROLE_ADMIN;
        }
        if (normalized.equals("STAFF") || normalized.equals("ROLE_STAFF")) {
            return ROLE_STAFF;
        }
        throw new IllegalArgumentException("Unknown role: " + value);
    }
}
