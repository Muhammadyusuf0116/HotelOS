package com.hotelos.gateway.config;

import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class GatewayConfig {

    @Bean
    public RouterFunction<ServerResponse> receptionRoute() {
        return GatewayRouterFunctions.route("reception-service")
                .route(RequestPredicates.path("/api/reception/**"), HandlerFunctions.http("http://localhost:8081"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> housekeepingRoute() {
        return GatewayRouterFunctions.route("housekeeping-service")
                .route(RequestPredicates.path("/api/housekeeping/**"), HandlerFunctions.http("http://localhost:8082"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> roomServiceRoute() {
        return GatewayRouterFunctions.route("room-service")
                .route(RequestPredicates.path("/api/roomservice/**"), HandlerFunctions.http("http://localhost:8083"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> maintenanceRoute() {
        return GatewayRouterFunctions.route("maintenance-service")
                .route(RequestPredicates.path("/api/maintenance/**"), HandlerFunctions.http("http://localhost:8084"))
                .build();
    }
}
