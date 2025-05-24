package com.example.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.example.DatabaseManager;
import com.example.model.User;

/**
 * Service responsible for managing friend requests and friend relationships.
 * This is part of Łukasz's module for friend management.
 */
public class FriendService {

    private final DatabaseManager db;

    /**
     * Constructor
     *
     * @param db Reference to the application's database manager
     */
    public FriendService(DatabaseManager db) {
        this.db = db;
        System.out.println("DEBUG: FriendService constructor - db is " + (db == null ? "NULL" : "initialized"));
    }

    /**
     * Searches for a user by username.
     */
    public User getUserByUsername(String username) {
        System.out.println("DEBUG: getUserByUsername called with username: " + username);
        System.out.println("DEBUG: db is " + (db == null ? "NULL" : "initialized"));

        try {
            String sql = "SELECT * FROM users WHERE username = ?";
            Connection conn = db.getConnection();
            System.out.println("DEBUG: Connection obtained: " + (conn == null ? "NULL" : "valid"));

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println("DEBUG: User found in database");
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setFullName(rs.getString("full_name"));
                user.setProfilePicture(rs.getString("profile_picture"));
                user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                return user;
            } else {
                System.out.println("DEBUG: No user found with username: " + username);
            }
            return null;
        } catch (Exception e) {
            System.err.println("Error fetching user by username: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Sends a friend request from one user to another.
     */
    public boolean sendFriendRequest(int fromUserId, int toUserId) {
        if (fromUserId == toUserId) {
            System.out.println("Cannot send friend request to yourself.");
            return false;
        }

        String checkSql = "SELECT status FROM friends " +
                "WHERE (user_id = ? AND friend_id = ?) " +
                "OR (user_id = ? AND friend_id = ?)";

        String insertSql = "INSERT INTO friends (user_id, friend_id, status) " +
                "VALUES (?, ?, 'pending')";

        String acceptReverseSql = "UPDATE friends SET status = 'accepted' " +
                "WHERE user_id = ? AND friend_id = ? AND status = 'pending'";

        try (
                Connection conn = db.getConnection();
                PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setInt(1, fromUserId);
            checkStmt.setInt(2, toUserId);
            checkStmt.setInt(3, toUserId);
            checkStmt.setInt(4, fromUserId);

            ResultSet rs = checkStmt.executeQuery();
            while (rs.next()) {
                String status = rs.getString("status");
                if (status.equals("accepted") || status.equals("pending")) {
                    System.out.println("Friend request already exists or you're already friends.");
                    return false;
                }
            }

            // Czy użytkownik B już zaprosił użytkownika A?
            try (
                    PreparedStatement acceptStmt = conn.prepareStatement(acceptReverseSql)) {
                acceptStmt.setInt(1, toUserId);
                acceptStmt.setInt(2, fromUserId);
                int updated = acceptStmt.executeUpdate();
                if (updated > 0) {
                    System.out.println("Reverse pending request found — accepted automatically.");
                    return true;
                }
            }

            // Wstaw nowe zaproszenie
            try (
                    PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setInt(1, fromUserId);
                insertStmt.setInt(2, toUserId);
                insertStmt.executeUpdate();
                return true;
            }

        } catch (Exception e) {
            System.err.println("Error sending friend request: " + e.getMessage());
            return false;
        }
    }

    /**
     * Accepts a friend request.
     */
    public boolean acceptFriendRequest(int userId, int requesterId) {
        String updateSql = "UPDATE friends " +
                "SET status = 'accepted' " +
                "WHERE user_id = ? AND friend_id = ? AND status = 'pending'";

        String insertReverseSql = "INSERT OR IGNORE INTO friends (user_id, friend_id, status) " +
                "VALUES (?, ?, 'accepted')";

        try (
                Connection conn = db.getConnection();
                PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
            updateStmt.setInt(1, requesterId);
            updateStmt.setInt(2, userId);

            int updated = updateStmt.executeUpdate();
            if (updated == 0) {
                System.out.println("No pending request to accept.");
                return false;
            }

            // Dodaj relację w drugą stronę (jeśli nie istnieje)
            try (PreparedStatement insertStmt = conn.prepareStatement(insertReverseSql)) {
                insertStmt.setInt(1, userId);
                insertStmt.setInt(2, requesterId);
                insertStmt.executeUpdate();
            }

            return true;

        } catch (Exception e) {
            System.err.println("Error accepting friend request: " + e.getMessage());
            return false;
        }
    }

    /**
     * Rejects a friend request.
     */
    public boolean rejectFriendRequest(int userId, int requesterId) {
        String deleteSql = "DELETE FROM friends " +
                "WHERE user_id = ? AND friend_id = ? AND status = 'pending'";

        try (
                Connection conn = db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(deleteSql)) {
            stmt.setInt(1, requesterId);
            stmt.setInt(2, userId);

            int deleted = stmt.executeUpdate();
            if (deleted > 0) {
                System.out.println("Friend request rejected.");
                return true;
            } else {
                System.out.println("No pending request to reject.");
                return false;
            }

        } catch (Exception e) {
            System.err.println("Error rejecting friend request: " + e.getMessage());
            return false;
        }
    }

    /**
     * Removes a friend connection.
     */
    public boolean removeFriend(int userId, int friendId) {
        String deleteSql = "DELETE FROM friends " +
                "WHERE ((user_id = ? AND friend_id = ?) OR (user_id = ? AND friend_id = ?)) " +
                "AND status = 'accepted'";

        try (
                Connection conn = db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(deleteSql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, friendId);
            stmt.setInt(3, friendId);
            stmt.setInt(4, userId);

            int deleted = stmt.executeUpdate();
            if (deleted >= 1) {
                System.out.println("Friend removed.");
                return true;
            } else {
                System.out.println("No friend to remove.");
                return false;
            }

        } catch (Exception e) {
            System.err.println("Error removing friend: " + e.getMessage());
            return false;
        }
    }

    /**
     * Returns a list of accepted friends for a user.
     */
    public List<User> getFriends(int userId) {
        List<User> friends = new ArrayList<>();

        String sql = "SELECT u.* FROM users u " +
                "JOIN friends f ON f.friend_id = u.id " +
                "WHERE f.user_id = ? AND f.status = 'accepted'";

        try (
                Connection conn = db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setFullName(rs.getString("full_name"));
                user.setProfilePicture(rs.getString("profile_picture"));
                user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());

                friends.add(user);
            }

            rs.close();
        } catch (Exception e) {
            System.err.println("Error fetching friends list: " + e.getMessage());
        }

        return friends;
    }

    /**
     * Returns a list of pending friend requests received by the user.
     */
    public List<User> getPendingRequests(int userId) {
        List<User> pending = new ArrayList<>();

        String sql = "SELECT u.* FROM users u " +
                "JOIN friends f ON f.user_id = u.id " +
                "WHERE f.friend_id = ? AND f.status = 'pending'";

        try (
                Connection conn = db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setFullName(rs.getString("full_name"));
                user.setProfilePicture(rs.getString("profile_picture"));
                user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());

                pending.add(user);
            }

            rs.close();
        } catch (Exception e) {
            System.err.println("Error fetching pending friend requests: " + e.getMessage());
        }

        return pending;
    }

    /**
     * Returns a list of friend requests sent by the user that are still pending.
     */
    public List<User> getSentRequests(int userId) {
        List<User> sent = new ArrayList<>();

        String sql = "SELECT u.* FROM users u " +
                "JOIN friends f ON f.friend_id = u.id " +
                "WHERE f.user_id = ? AND f.status = 'pending'";

        try (
                Connection conn = db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setFullName(rs.getString("full_name"));
                user.setProfilePicture(rs.getString("profile_picture"));
                user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());

                sent.add(user);
            }

            rs.close();
        } catch (Exception e) {
            System.err.println("Error fetching sent friend requests: " + e.getMessage());
        }

        return sent;
    }

    /**
     * Checks if two users are friends.
     */
    public boolean areFriends(int userId1, int userId2) {
        String sql = "SELECT 1 FROM friends " +
                "WHERE ((user_id = ? AND friend_id = ?) OR (user_id = ? AND friend_id = ?)) " +
                "AND status = 'accepted' " +
                "LIMIT 1";

        try (
                Connection conn = db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId1);
            stmt.setInt(2, userId2);
            stmt.setInt(3, userId2);
            stmt.setInt(4, userId1);

            ResultSet rs = stmt.executeQuery();
            boolean result = rs.next();
            rs.close();
            return result;

        } catch (Exception e) {
            System.err.println("Error checking friendship: " + e.getMessage());
            return false;
        }
    }

}
