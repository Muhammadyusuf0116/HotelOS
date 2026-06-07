package com.hotelos.gateway.controller;

import com.hotelos.gateway.model.User;
import com.hotelos.gateway.model.LoginRequest;
import com.hotelos.gateway.model.LoginResponse;
import com.hotelos.gateway.model.MessageResponse;
import com.hotelos.gateway.service.AuthService;
import com.hotelos.gateway.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication APIs", description = "Endpoints for user registration and JWT authentication")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/register")
    @Operation(
            summary = "Register User",
            description = "Registers a new user (Staff or Admin) and hashes the password"
    )
    @ApiResponse(responseCode = "200", description = "User registered successfully",
            content = @Content(schema = @Schema(implementation = User.class)))
    public ResponseEntity<?> register(@RequestBody User user) {
        try {
            User registered = authService.register(user);
            return ResponseEntity.ok(registered);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/login")
    @Operation(
            summary = "Login User",
            description = "Authenticates user credentials and generates a JWT Bearer Token"
    )
    @ApiResponse(responseCode = "200", description = "Token generated successfully",
            content = @Content(schema = @Schema(implementation = LoginResponse.class)))
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            Map<String, String> loginMap = authService.login(request.getUsername(), request.getPassword());
            LoginResponse response = new LoginResponse(
                    loginMap.get("token"),
                    loginMap.get("username"),
                    loginMap.get("role")
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(401).body(new MessageResponse("Invalid username or password."));
        }
    }

    @GetMapping("/me")
    @Operation(
            summary = "Get Current User Details",
            description = "Returns the details of the currently authenticated session user"
    )
    public ResponseEntity<?> me() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            User user = userService.findByUsername(userDetails.getUsername());
            // Exclude password in response
            user.setPassword(null);
            return ResponseEntity.ok(user);
        }
        return ResponseEntity.status(401).body(new MessageResponse("Unauthorized"));
    }
}
