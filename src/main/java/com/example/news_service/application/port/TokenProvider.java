package com.example.news_service.application.port;

public interface TokenProvider {

    /**
     * Generate access token for user
     */
    String generateAccessToken(Long userId, String username);

    /**
     * Generate refresh token for user
     */
    String generateRefreshToken(Long userId);

    /**
     * Validate token
     */
    boolean validateToken(String token);

    /**
     * Extract user ID from token
     */
    Long getUserIdFromToken(String token);

    /**
     * Extract username from token
     */
    String getUsernameFromToken(String token);

    /**
     * Get access token expiration time in milliseconds
     */
    Long getAccessTokenExpiration();

    /**
     * Get refresh token expiration time in milliseconds
     */
    Long getRefreshTokenExpiration();
}