package com.example.model;

import java.time.LocalDateTime;

/**
 * Represents a user in the sports events application.
 * This class is part of Mateusz's module for user authentication and profile management.
 */
public class User {
    private int id;
    private String username;
    private String password; // Note: In a real app, this would be stored securely (hashed)
    private String email;
    private String fullName;
    private String profilePicture;
    private LocalDateTime createdAt;
    
    // Constructors
    public User() {
    }
    
    public User(int id, String username, String email, String fullName) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.fullName = fullName;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public String getProfilePicture() {
        return profilePicture;
    }
    
    public void setProfilePicture(String profilePicture) {
        this.profilePicture = profilePicture;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    @Override
    public String toString() {
        return "User [id=" + id + ", username=" + username + ", email=" + email + ", fullName=" + fullName + "]";
    }
    
    // TODO: Implement additional methods for user authentication and profile management
    // This will be part of Mateusz's module
}
