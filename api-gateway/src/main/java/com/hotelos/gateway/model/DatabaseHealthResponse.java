package com.hotelos.gateway.model;

public record DatabaseHealthResponse(
    String status,
    String database,
    String latency
) {}
