package com.example.news_service.domain.repository;

import com.example.news_service.domain.model.User;
import com.example.news_service.domain.model.UserStatus;

import java.util.Optional;

/**
 * Repository interface for User (Port in Clean Architecture)
 */
public interface UserRepository {

    /**
     * Save a user (create or update)
     */
    User save(User user);

    /**
     * Find user by ID
     */
    Optional<User> findById(Long id);

    /**
     * Find user by username
     */
    Optional<User> findByUsername(String username);

    /**
     * Find user by email
     */
    Optional<User> findByEmail(String email);

    /**
     * Find all users with pagination
     */
    Page<User> findAll(Pageable pageable);

    /**
     * Find users by status
     */
    Page<User> findByStatus(UserStatus status, Pageable pageable);

    /**
     * Delete user by ID
     */
    void deleteById(Long id);

    /**
     * Check if username exists
     */
    boolean existsByUsername(String username);

    /**
     * Check if email exists
     */
    boolean existsByEmail(String email);

    /**
     * Count total users
     */
    long count();
}