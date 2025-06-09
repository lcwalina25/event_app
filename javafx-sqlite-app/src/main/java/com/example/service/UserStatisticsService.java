package com.example.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

import com.example.DatabaseManager;

/**
 * Service for calculating and retrieving user statistics.
 */
public class UserStatisticsService {

    private final DatabaseManager dbManager;

    public UserStatisticsService(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    /**
     * Get comprehensive statistics for a user
     *
     * @param userId The user ID
     * @return Map containing various statistics
     */
    public Map<String, Object> getUserStatistics(int userId) {
        Map<String, Object> stats = new HashMap<>();

        // Safely add statistics with proper null handling
        stats.put("eventsParticipated", Integer.valueOf(getEventsParticipatedCount(userId)));
        stats.put("eventsCreated", Integer.valueOf(getEventsCreatedCount(userId)));
        stats.put("friendsCount", Integer.valueOf(getFriendsCount(userId)));

        String favoriteSport = getFavoriteSport(userId);
        stats.put("favoriteSport", favoriteSport != null ? favoriteSport : "None");

        stats.put("averageRating", Double.valueOf(getAverageRating(userId)));
        stats.put("organizerRating", Double.valueOf(getOrganizerRating(userId)));
        stats.put("totalReviews", Integer.valueOf(getTotalRatingsCount(userId)));

        return stats;
    }

    /**
     * Get the number of events a user has participated in (excluding events they created)
     *
     * @param userId The user ID
     * @return Number of events participated (not created by user)
     */
    public int getEventsParticipatedCount(int userId) {
        String sql = "SELECT COUNT(DISTINCT p.event_id) " +
                    "FROM participants p " +
                    "JOIN events e ON p.event_id = e.id " +
                    "WHERE p.user_id = ? AND e.creator_id != ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (Exception e) {
            System.err.println("Error getting events participated count: " + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    /**
     * Get the number of friends a user has
     *
     * @param userId The user ID
     * @return Number of friends
     */
    public int getFriendsCount(int userId) {
        String sql = "SELECT COUNT(*) FROM friends WHERE user_id = ? AND status = 'accepted'";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (Exception e) {
            System.err.println("Error getting friends count: " + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    /**
     * Get the user's favorite sport based on past events
     *
     * @param userId The user ID
     * @return The most frequent sport type or "None" if no events
     */
    public String getFavoriteSport(int userId) {
        String sql = "SELECT e.sport_type, COUNT(*) as count " +
                    "FROM events e " +
                    "JOIN participants p ON e.id = p.event_id " +
                    "WHERE p.user_id = ? " +
                    "GROUP BY e.sport_type " +
                    "ORDER BY count DESC " +
                    "LIMIT 1";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("sport_type");
                }
            }
        } catch (Exception e) {
            System.err.println("Error getting favorite sport: " + e.getMessage());
            e.printStackTrace();
        }

        return "None";
    }

    /**
     * Get the user's average rating as a participant
     *
     * @param userId The user ID
     * @return Average rating or 0.0 if no ratings
     */
    public double getAverageRating(int userId) {
        String sql = "SELECT AVG(CAST(r.rating AS REAL)) as avg_rating " +
                    "FROM reviews r " +
                    "WHERE r.reviewer_id = ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    double avgRating = rs.getDouble("avg_rating");
                    return Math.round(avgRating * 100.0) / 100.0;
                }
            }
        } catch (Exception e) {
            System.err.println("Error getting average rating: " + e.getMessage());
            e.printStackTrace();
        }

        return 0.0;
    }

    /**
     * Get the number of events a user has created
     *
     * @param userId The user ID
     * @return Number of events created
     */
    public int getEventsCreatedCount(int userId) {
        String sql = "SELECT COUNT(*) FROM events WHERE creator_id = ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (Exception e) {
            System.err.println("Error getting events created count: " + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    /**
     * Get the total number of ratings a user has given
     *
     * @param userId The user ID
     * @return Number of ratings given
     */
    public int getTotalRatingsCount(int userId) {
        String sql = "SELECT COUNT(*) FROM reviews WHERE reviewer_id = ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (Exception e) {
            System.err.println("Error getting total ratings count: " + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    /**
     * Get the user's rating as an organizer (average rating of their events)
     *
     * @param userId The user ID
     * @return Average organizer rating or 0.0 if no ratings
     */
    public double getOrganizerRating(int userId) {
        String sql = "SELECT AVG(CAST(r.rating AS REAL)) as avg_rating " +
                    "FROM reviews r " +
                    "JOIN events e ON r.event_id = e.id " +
                    "WHERE e.creator_id = ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    double avgRating = rs.getDouble("avg_rating");
                    return Math.round(avgRating * 100.0) / 100.0;
                }
            }
        } catch (Exception e) {
            System.err.println("Error getting organizer rating: " + e.getMessage());
            e.printStackTrace();
        }

        return 0.0;
    }
}
