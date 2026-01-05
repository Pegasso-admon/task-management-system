package com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.controller;

import com.projectmanagement.taskmanagement.domain.port.in.AuthUseCase;
import com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.request.LoginRequest;
import com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.request.RegisterRequest;
import com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.response.AuthResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * REST controller for authentication operations.
 * Handles user registration and login.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication endpoints")
public class AuthController {

    private final AuthUseCase authUseCase;

    /**
     * Registers a new user.
     *
     * @param request the registration request
     * @return authentication response with JWT token
     */
    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a new user account and returns a JWT token")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        com.projectmanagement.taskmanagement.domain.model.AuthResult result = authUseCase.register(request.username(),
                request.email(), request.password());

        return ResponseEntity.ok(AuthResponse.builder()
                .token(result.token())
                .username(result.user().getUsername())
                .email(result.user().getEmail().getValue())
                .userId(result.user().getId())
                .build());
    }

    /**
     * Authenticates a user.
     *
     * @param request the login request
     * @return authentication response with JWT token
     */
    @PostMapping("/login")
    @Operation(summary = "Login user", description = "Authenticates a user and returns a JWT token")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        com.projectmanagement.taskmanagement.domain.model.AuthResult result = authUseCase.login(request.username(),
                request.password());

        return ResponseEntity.ok(AuthResponse.builder()
                .token(result.token())
                .username(result.user().getUsername())
                .email(result.user().getEmail().getValue())
                .userId(result.user().getId())
                .build());
    }
}
