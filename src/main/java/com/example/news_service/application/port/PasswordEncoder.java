package com.example.news_service.application.port;

public interface PasswordEncoder {

    /**
     * Encode raw password
     */
    String encode(String rawPassword);

    /**
     * Check if raw password matches encoded password
     */
    boolean matches(String rawPassword, String encodedPassword);
}