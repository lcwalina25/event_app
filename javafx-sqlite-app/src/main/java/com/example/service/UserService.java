package com.example.service;

import java.util.List;
import com.example.model.User;
import com.example.model.Notification;

/**
 * Service for user management, authentication, and profile operations.
 * This class is part of Mateusz's module for user authentication and profile management.
 */
public class UserService {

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
        // TODO: Implement user registration with password hashing
        // This will be implemented by Mateusz
        
        return null; // Placeholder return
    }

    /**
     * Authenticate a user with username and password
     *
     * @param username The username
     * @param password The password
     * @return The authenticated User object if successful, null otherwise
     */
    public User login(String username, String password) {
        // TODO: Implement user authentication with password verification
        // This will be implemented by Mateusz
        try{
            String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

            PreparedStatement preparedStatement = dbConnection.preparedStatement(sql);
            preparedStatement.setString(1, username);

            ResultSet rs = preparedStatement.executeQuery();
            if (rs.next()) {
                String storedPassword = rs.getString("password");
                boolean passwordMatches = password.equals(storedPassword); // Replace with proper hashing check
                if (passwordMatches) {
                    User user = new User();
                    user.setId(rs.getInt("id"));
                    user.setUsername(rs.getString("username"));
                    user.setEmail(rs.getString("email"));
                    user.setFullName(rs.getString("full_name"));
                    user.setProfilePicture(rs.getString("profile_picture"));

                    return user;
                }
            }

            return null; // Placeholder return
        } catch (Exception e) {
            System.err.println("Error during login: " + e.getMessage());
            return null;
    }

    /**
     * Update a user's profile information
     *
     * @param userId The user ID
     * @param email The new email (or null if no change)
     * @param fullName The new full name (or null if no change)
     * @param profilePicture The new profile picture path (or null if no change)
     * @return true if update was successful, false otherwise
     */
    public boolean updateUserProfile(int userId, String email, String fullName, String profilePicture) {
        // TODO: Implement user profile update
        // This will be implemented by Mateusz

        return false; // Placeholder return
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
        // TODO: Implement password change with verification
        // This will be implemented by Mateusz

        return false; // Placeholder return
    }

    /**
     * Get a user by their ID
     *
     * @param userId The user ID
     * @return The User object if found, null otherwise
     */
    public User getUserById(int userId) {
        // TODO: Implement user lookup by ID
        // This will be implemented by Mateusz

        return null; // Placeholder return
    }

    /**
     * Get a user by their username
     *
     * @param username The username
     * @return The User object if found, null otherwise
     */
    public User getUserByUsername(String username) {
        // TODO: Implement user lookup by username
        // This will be implemented by Mateusz

        return null; // Placeholder return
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
