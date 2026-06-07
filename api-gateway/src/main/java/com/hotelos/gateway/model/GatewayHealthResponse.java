package com.hotelos.gateway.model;

public record GatewayHealthResponse(
    String status,
    String service
) {}
