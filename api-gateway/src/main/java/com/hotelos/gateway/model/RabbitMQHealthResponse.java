package com.hotelos.gateway.model;

public record RabbitMQHealthResponse(
    String status,
    String broker,
    String activeQueues
) {}
