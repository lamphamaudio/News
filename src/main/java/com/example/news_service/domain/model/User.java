package com.example.news_service.domain.model;

import com.example.news_service.domain.exception.DomainException;
import lombok.Getter;

import java.util.regex.Pattern;

/**
 * User domain entity
 * Represents a user in the system with business rules
 */
@Getter
public class User extends BaseEntity {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private String username;
    private String email;
    private String password; // Hashed password
    private String fullName;
    private String avatarUrl;
    private UserRole role;
    private UserStatus status;

    // Private constructor to enforce factory method
    private User() {
        super();
    }

    /**
     * Factory method to create a new user
     */
    public static User create(String username, String email, String password, String fullName) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(password);
        user.setFullName(fullName);
        user.role = UserRole.READER;
        user.status = UserStatus.ACTIVE;
        return user;
    }

    // Business logic methods

    public void setUsername(String username) {
        validateUsername(username);
        this.username = username;
        markAsUpdated();
    }

    public void setEmail(String email) {
        validateEmail(email);
        this.email = email.toLowerCase();
        markAsUpdated();
    }

    public void setPassword(String password) {
        if (password == null || password.length() < 8) {
            throw new DomainException("Password must be at least 8 characters");
        }
        this.password = password;
        markAsUpdated();
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new DomainException("Full name cannot be empty");
        }
        this.fullName = fullName.trim();
        markAsUpdated();
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
        markAsUpdated();
    }

    public void promoteToEditor() {
        if (this.role == UserRole.ADMIN) {
            throw new DomainException("Admin cannot be demoted to editor");
        }
        this.role = UserRole.EDITOR;
        markAsUpdated();
    }

    public void promoteToAdmin() {
        this.role = UserRole.ADMIN;
        markAsUpdated();
    }

    public void activate() {
        this.status = UserStatus.ACTIVE;
        markAsUpdated();
    }

    public void deactivate() {
        this.status = UserStatus.INACTIVE;
        markAsUpdated();
    }

    public void ban() {
        this.status = UserStatus.BANNED;
        markAsUpdated();
    }

    public boolean isActive() {
        return this.status == UserStatus.ACTIVE;
    }

    public boolean canEditArticles() {
        return this.role == UserRole.EDITOR || this.role == UserRole.ADMIN;
    }

    public boolean isAdmin() {
        return this.role == UserRole.ADMIN;
    }

    // Validation methods

    private void validateUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new DomainException("Username cannot be empty");
        }
        if (username.length() < 3 || username.length() > 50) {
            throw new DomainException("Username must be between 3 and 50 characters");
        }
        if (!username.matches("^[a-zA-Z0-9_-]+$")) {
            throw new DomainException("Username can only contain letters, numbers, underscore and hyphen");
        }
    }

    private void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new DomainException("Email cannot be empty");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new DomainException("Invalid email format");
        }
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + getId() +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                ", status=" + status +
                '}';
    }
}