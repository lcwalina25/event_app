package com.example.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

import java.sql.SQLException;
import com.example.DatabaseManager;
import com.example.model.Notification;
import com.example.model.User;

/**
 * Service for user management, authentication, and profile operations.
 * This class is part of Mateusz's module for user authentication and profile management.
 */
public class UserService {

    private Connection dbConnection;
    private final DatabaseManager dbManager;


    public UserService(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        if (this.dbManager == null) {
            throw new IllegalStateException("DatabaseManager is not initialized.");
        }
        this.dbConnection = dbManager.getConnection();

    }

    /**
     * Register a new user in the system
     *
     * @param username The username
     * @param password The password (will be hashed before storage)
     * @param email The email address
     * @param fullName The user's full name
     * @return The new User object if registration is successful, null otherwise
     */
    public User registerUser(String username, String password, String email, String fullName) {
        try {
            String sql = "INSERT INTO users (username, password, email, full_name) VALUES (?, ?, ?, ?)";
            Connection conn = dbManager.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password); // TODO: hash password in production
            stmt.setString(3, email);
            stmt.setString(4, fullName);
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                User user = new User();
                user.setUsername(username);
                user.setEmail(email);
                user.setFullName(fullName);
                return user;
            }
            return null;
        } catch (Exception e) {
            System.err.println("Registration error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Authenticate a user with username and password
     *
     * @param username The username
     * @param password The password
     * @return The authenticated User object if successful, null otherwise
     */
    public User login(String username, String password) {
        try {
            String sql = "SELECT * FROM users WHERE username = ?";
            Connection conn = dbManager.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String storedPassword = rs.getString("password");
                if (password.equals(storedPassword)) { // TODO: hash check in production
                    User user = new User();
                    user.setId(rs.getInt("id"));
                    user.setUsername(rs.getString("username"));
                    user.setEmail(rs.getString("email"));
                    user.setFullName(rs.getString("full_name"));
                    user.setProfilePicture(rs.getString("profile_picture"));
                    return user;
                }
            }
            return null;
        } catch (Exception e) {
            System.err.println("Error during login: " + e.getMessage());
            return null;
        }
    }

    /**
     * Update a user's profile information
     *
     * @param userId The user ID
     * @param email The new email (or null if no change)
     * @param fullName The new full name (or null if no change)
     * @return true if update was successful, false otherwise
     */
    public boolean updateUserProfile(int userId, String email, String fullName) {
        // TODO: Implement user profile update
        // This will be implemented by Mateusz
        String sql = "UPDATE users SET email = ?, full_name = ?, WHERE id = ?";
        try {
            PreparedStatement stmt = dbConnection.prepareStatement(sql);
            stmt.setString(1, email);
            stmt.setString(2, fullName);
            stmt.setInt(3, userId);
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Error updating user profile: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Change a user's password
     *
     * @param userId The user ID
     * @param currentPassword The current password for verification
     * @param newPassword The new password
     * @return true if password change was successful, false otherwise
     */
    public boolean changePassword(int userId, String currentPassword, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE id = ? AND password = ?";
        try {
            PreparedStatement stmt = dbConnection.prepareStatement(sql);
            stmt.setString(1, newPassword); // TODO: hash password in production
            stmt.setInt(2, userId);
            stmt.setString(3, currentPassword); // TODO: hash password in production
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Error changing password: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Get a user by their ID
     *
     * @param userId The user ID
     * @return The User object if found, null otherwise
     */
    public User getUserById(int userId) {
        String query = "SELECT * FROM users WHERE id = ?";

        try {

            Connection conn = dbManager.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                // Add other user fields as needed
                return user;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Get a user by their username
     *
     * @param username The username
     * @return The User object if found, null otherwise
     */
    public User getUserByUsername(String username) {
        try {
            String sql = "SELECT * FROM users WHERE username = ?";
            Connection conn = dbManager.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setFullName(rs.getString("full_name"));
                user.setProfilePicture(rs.getString("profile_picture"));
                user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                return user;
            }
            return null;
        } catch (Exception e) {
            System.err.println("Error fetching user by username: " + e.getMessage());
            return null;
        }
    }

    /**
     * Get notifications for a user
     *
     * @param userId The user ID
     * @param unreadOnly If true, only return unread notifications
     * @return List of notifications for the user
     */
    public List<Notification> getNotifications(int userId, boolean unreadOnly) {
        // TODO: Implement fetching notifications for a user
        // This will be implemented by Mateusz

        return null; // Placeholder return
    }

    /**
     * Mark a notification as read
     *
     * @param notificationId The notification ID
     * @return true if successful, false otherwise
     */
    public boolean markNotificationAsRead(int notificationId) {
        // TODO: Implement marking notification as read
        // This will be implemented by Mateusz

        return false; // Placeholder return
    }

    /**
     * Create a new notification for a user
     *
     * @param notification The notification to create
     * @return true if successful, false otherwise
     */
    public boolean createNotification(Notification notification) {
        // TODO: Implement notification creation
        // This will be implemented by Mateusz

        return false; // Placeholder return
    }
}
