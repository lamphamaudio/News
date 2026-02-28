package com.example.news_service.interfaces.rest.controller;

import com.example.news_service.application.dto.Response.ApiResponse;
import com.example.news_service.application.dto.Response.AuthResponse;
import com.example.news_service.application.dto.Response.UserResponse;
import com.example.news_service.application.dto.UserRequest.LoginRequest;
import com.example.news_service.application.dto.UserRequest.RegisterRequest;
import com.example.news_service.application.service.AuthService;
import com.example.news_service.infrastructure.security.CurrentUser;
import com.example.news_service.infrastructure.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for authentication endpoints
 */
@Slf4j
@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "User authentication and registration APIs")
public class AuthController {

        private final AuthService authService;

        /**
         * Register a new user
         */
        @PostMapping("/register")
        @Operation(summary = "Register new user", description = "Create a new user account")
        public ResponseEntity<ApiResponse<AuthResponse>> register(
                        @Valid @RequestBody RegisterRequest request) {

                log.info("Registration request for username: {}", request.getUsername());

                AuthResponse response = authService.register(request);

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(ApiResponse.success("User registered successfully", response));
        }

        /**
         * Login user
         */
        @PostMapping("/login")
        @Operation(summary = "User login", description = "Authenticate user and get access token")
        public ResponseEntity<ApiResponse<AuthResponse>> login(
                        @Valid @RequestBody LoginRequest request) {

                log.info("Login request for: {}", request.getUsernameOrEmail());

                AuthResponse response = authService.login(request);

                return ResponseEntity.ok(
                                ApiResponse.success("Login successful", response));
        }

        /**
         * Refresh access token
         */
        @PostMapping("/refresh")
        @Operation(summary = "Refresh token", description = "Get new access token using refresh token")
        public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
                        @RequestHeader("Authorization") String refreshToken) {

                log.info("Token refresh request");

                // Remove "Bearer " prefix if present
                String token = refreshToken.startsWith("Bearer ")
                                ? refreshToken.substring(7)
                                : refreshToken;

                AuthResponse response = authService.refreshToken(token);

                return ResponseEntity.ok(
                                ApiResponse.success("Token refreshed successfully", response));
        }

        /**
         * Get current authenticated user
         */
        @GetMapping("/me")
        @Operation(summary = "Get current user", description = "Get currently authenticated user information")
        public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(
                        @CurrentUser UserPrincipal currentUser) {

                log.info("Get current user request: {}", currentUser.getId());

                UserResponse response = authService.getCurrentUser(currentUser.getId());

                return ResponseEntity.ok(
                                ApiResponse.success(response));
        }

        /**
         * Logout (client-side token removal)
         */
        @PostMapping("/logout")
        @Operation(summary = "Logout", description = "Logout user (client should remove token)")
        public ResponseEntity<ApiResponse<String>> logout() {
                log.info("Logout request");

                return ResponseEntity.ok(
                                ApiResponse.success("Logout successful. Please remove token from client."));
        }
}
