package com.example.news_service.domain.model;

/**
 * User role enum
 */
public enum UserRole {
    READER,     // Can read articles and comment
    EDITOR,     // Can create and edit articles
    ADMIN       // Full access
}