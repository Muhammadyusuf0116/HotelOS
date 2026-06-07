package com.hotelos.gateway.controller;

import com.hotelos.gateway.model.*;
import com.hotelos.gateway.service.DashboardService;
import com.hotelos.gateway.service.SystemStatisticsService;
import com.hotelos.gateway.service.UserManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@SecurityRequirement(name = "BearerAuth")
@Tag(name = "Admin APIs", description = "Administrative operations (User management, reports, system status)")
public class AdminController {

    private final UserManagementService userManagementService;
    private final DashboardService dashboardService;
    private final SystemStatisticsService statisticsService;

    public AdminController(UserManagementService userManagementService,
                           DashboardService dashboardService,
                           SystemStatisticsService statisticsService) {
        this.userManagementService = userManagementService;
        this.dashboardService = dashboardService;
        this.statisticsService = statisticsService;
    }

    // --- USER MANAGEMENT ---

    @PostMapping("/users")
    @Operation(summary = "Create User", description = "Creates a new user record in the system database")
    public ResponseEntity<User> createUser(@RequestBody User user) {
        return ResponseEntity.ok(userManagementService.createUser(user));
    }

    @GetMapping("/users")
    @Operation(summary = "Get All Users", description = "Returns a list of all registered users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userManagementService.getAllUsers());
    }

    @GetMapping("/users/{id}")
    @Operation(summary = "Get User by ID", description = "Retrieves user details by their database ID")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userManagementService.getUserById(id));
    }

    @PutMapping("/users/{id}")
    @Operation(summary = "Update User Details", description = "Updates profile email or role of an existing user")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        return ResponseEntity.ok(userManagementService.updateUser(id, user));
    }

    @DeleteMapping("/users/{id}")
    @Operation(summary = "Delete User", description = "Permanently removes a user record from the database")
    public ResponseEntity<MessageResponse> deleteUser(@PathVariable Long id) {
        userManagementService.deleteUser(id);
        return ResponseEntity.ok(new MessageResponse("User deleted successfully."));
    }

    @PutMapping("/users/{id}/enable")
    @Operation(summary = "Enable User", description = "Unblocks user login authority")
    public ResponseEntity<MessageResponse> enableUser(@PathVariable Long id) {
        userManagementService.enableUser(id);
        return ResponseEntity.ok(new MessageResponse("User enabled successfully."));
    }

    @PutMapping("/users/{id}/disable")
    @Operation(summary = "Disable User", description = "Blocks user login capability")
    public ResponseEntity<MessageResponse> disableUser(@PathVariable Long id) {
        userManagementService.disableUser(id);
        return ResponseEntity.ok(new MessageResponse("User disabled successfully."));
    }

    @PutMapping("/users/{id}/reset-password")
    @Operation(summary = "Reset Password", description = "Sets a new encrypted password for the user")
    public ResponseEntity<MessageResponse> resetPassword(@PathVariable Long id, @RequestBody ResetPasswordRequest request) {
        String newPassword = request.getPassword();
        if (newPassword == null || newPassword.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Password cannot be empty."));
        }
        userManagementService.resetPassword(id, newPassword);
        return ResponseEntity.ok(new MessageResponse("Password reset successfully."));
    }

    // --- DASHBOARD & REPORTS ---

    @GetMapping("/dashboard")
    @Operation(summary = "Get Dashboard Summary", description = "Aggregates utilization rate, revenues, and active staff counts")
    public ResponseEntity<DashboardSummaryResponse> getDashboardSummary() {
        return ResponseEntity.ok(dashboardService.getDashboardSummary());
    }

    @GetMapping("/reports/room-utilization")
    @Operation(summary = "Get Room Utilization Report", description = "Calculates total clean, occupied, dirty, and maintenance rooms ratios")
    public ResponseEntity<RoomUtilizationResponse> getRoomUtilization() {
        return ResponseEntity.ok(statisticsService.getRoomUtilization());
    }

    @GetMapping("/reports/occupancy")
    @Operation(summary = "Get Occupancy Report", description = "Calculates weekly occupancy trends and stay averages")
    public ResponseEntity<OccupancyReportResponse> getOccupancyReport() {
        return ResponseEntity.ok(statisticsService.getOccupancyReport());
    }

    @GetMapping("/reports/revenue")
    @Operation(summary = "Get Revenue Report", description = "Aggregates room rent, service bills, VAT, and gross revenue")
    public ResponseEntity<RevenueReportResponse> getRevenueReport() {
        return ResponseEntity.ok(statisticsService.getRevenueReport());
    }

    // --- SYSTEM HEALTH ---

    @GetMapping("/health")
    @Operation(summary = "Get System Health Status", description = "Returns API Gateway state details")
    public ResponseEntity<GatewayHealthResponse> getHealth() {
        return ResponseEntity.ok(new GatewayHealthResponse("UP", "api-gateway"));
    }

    @GetMapping("/health/rabbitmq")
    @Operation(summary = "Get RabbitMQ Broker Status", description = "Checks connection state with RabbitMQ queue server")
    public ResponseEntity<RabbitMQHealthResponse> getRabbitMQHealth() {
        return ResponseEntity.ok(statisticsService.getRabbitMQStatus());
    }

    @GetMapping("/health/database")
    @Operation(summary = "Get Database Status", description = "Checks connection state with active user SQL schema")
    public ResponseEntity<DatabaseHealthResponse> getDatabaseHealth() {
        return ResponseEntity.ok(statisticsService.getDatabaseStatus());
    }
}
// Abstraction & Encapsulation: Controllers expose clean APIs while hiding statistics calculations.
