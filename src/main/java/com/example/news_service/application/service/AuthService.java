package com.example.news_service.application.service;

import com.example.news_service.application.dto.Response.AuthResponse;
import com.example.news_service.application.dto.Response.UserResponse;
import com.example.news_service.application.dto.UserRequest.LoginRequest;
import com.example.news_service.application.dto.UserRequest.RegisterRequest;
import com.example.news_service.application.mapper.UserMapper;
import com.example.news_service.application.port.PasswordEncoder;
import com.example.news_service.application.port.TokenProvider;
import com.example.news_service.domain.exception.DomainException;
import com.example.news_service.domain.exception.DuplicateEntityException;
import com.example.news_service.domain.model.User;
import com.example.news_service.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service for Authentication use cases
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final TokenProvider tokenProvider;

    /**
     * Register a new user
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Registering new user: {}", request.getUsername());

        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateEntityException("User", "username", request.getUsername());
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEntityException("User", "email", request.getEmail());
        }

        // Encode password
        String encodedPassword = passwordEncoder.encode(request.getPassword());

        // Create user domain entity
        User user = User.create(
                request.getUsername(),
                request.getEmail(),
                encodedPassword,
                request.getFullName()
        );

        // Save to repository
        User savedUser = userRepository.save(user);

        // Generate tokens
        String accessToken = tokenProvider.generateAccessToken(savedUser.getId(), savedUser.getUsername());
        String refreshToken = tokenProvider.generateRefreshToken(savedUser.getId());

        log.info("User registered successfully: {}", savedUser.getUsername());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getAccessTokenExpiration())
                .user(userMapper.toResponse(savedUser))
                .build();
    }

    /**
     * Authenticate user and generate tokens
     */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        log.info("User login attempt: {}", request.getUsernameOrEmail());

        // Find user by username or email
        User user = userRepository.findByUsername(request.getUsernameOrEmail())
                .or(() -> userRepository.findByEmail(request.getUsernameOrEmail()))
                .orElseThrow(() -> new DomainException("Invalid username/email or password"));

        // Check if user is active
        if (!user.isActive()) {
            throw new DomainException("Account is not active");
        }

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new DomainException("Invalid username/email or password");
        }

        // Generate tokens
        String accessToken = tokenProvider.generateAccessToken(user.getId(), user.getUsername());
        String refreshToken = tokenProvider.generateRefreshToken(user.getId());

        log.info("User logged in successfully: {}", user.getUsername());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getAccessTokenExpiration())
                .user(userMapper.toResponse(user))
                .build();
    }

    /**
     * Refresh access token
     */
    @Transactional(readOnly = true)
    public AuthResponse refreshToken(String refreshToken) {
        log.info("Refreshing access token");

        // Validate refresh token
        if (!tokenProvider.validateToken(refreshToken)) {
            throw new DomainException("Invalid or expired refresh token");
        }

        // Extract user ID from refresh token
        Long userId = tokenProvider.getUserIdFromToken(refreshToken);

        // Get user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new DomainException("User not found"));

        // Check if user is active
        if (!user.isActive()) {
            throw new DomainException("Account is not active");
        }

        // Generate new tokens
        String newAccessToken = tokenProvider.generateAccessToken(user.getId(), user.getUsername());
        String newRefreshToken = tokenProvider.generateRefreshToken(user.getId());

        log.info("Token refreshed successfully for user: {}", user.getUsername());

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getAccessTokenExpiration())
                .user(userMapper.toResponse(user))
                .build();
    }

    /**
     * Get current authenticated user
     */
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new DomainException("User not found"));

        return userMapper.toResponse(user);
    }
}