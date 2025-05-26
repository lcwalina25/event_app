package com.example.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.example.DatabaseManager;
import com.example.model.Review;
import com.example.model.User;

/**
 * Service for review and rating functionality.
 * This class is part of Dominik's module for reviews and ratings.
 */
public class ReviewService {

    private final DatabaseManager dbManager;

    /**
     * Constructor
     *
     * @param dbManager Database manager instance
     */
    public ReviewService(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    /**
     * Default constructor for legacy usage
     */
    public ReviewService() {
        this.dbManager = null;
    }

    /**
     * Create a new review for an event
     *
     * @param eventId    ID of the event
     * @param reviewerId ID of the user creating the review
     * @param rating     Rating value (1-5)
     * @param comment    Optional comment text
     * @return The created Review if successful, null otherwise
     */
    public Review createReview(int eventId, int reviewerId, int rating, String comment) {
        if (dbManager == null) {
            System.err.println("DatabaseManager not initialized");
            return null;
        }

        // Validate rating range
        if (rating < 1 || rating > 5) {
            System.err.println("Rating must be between 1 and 5");
            return null;
        }

        // Check if user has already reviewed this event
        if (hasUserReviewed(eventId, reviewerId)) {
            System.err.println("User has already reviewed this event");
            return null;
        }

        String sql = "INSERT INTO reviews (event_id, reviewer_id, rating, comment, created_at) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, eventId);
            stmt.setInt(2, reviewerId);
            stmt.setInt(3, rating);
            stmt.setString(4, comment);
            stmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        Review review = new Review(eventId, reviewerId, rating, comment);
                        review.setId(generatedKeys.getInt(1));
                        review.setCreatedAt(LocalDateTime.now());
                        return review;
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Error creating review: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Get a review by its ID
     *
     * @param reviewId ID of the review
     * @return The Review object if found, null otherwise
     */
    public Review getReviewById(int reviewId) {
        if (dbManager == null) {
            System.err.println("DatabaseManager not initialized");
            return null;
        }

        String sql = "SELECT * FROM reviews WHERE id = ?";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, reviewId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Review review = new Review();
                    review.setId(rs.getInt("id"));
                    review.setEventId(rs.getInt("event_id"));
                    review.setReviewerId(rs.getInt("reviewer_id"));
                    review.setRating(rs.getInt("rating"));
                    review.setComment(rs.getString("comment"));

                    Timestamp createdAtTs = rs.getTimestamp("created_at");
                    if (createdAtTs != null) {
                        review.setCreatedAt(createdAtTs.toLocalDateTime());
                    }

                    return review;
                }
            }

        } catch (Exception e) {
            System.err.println("Error retrieving review by ID: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Update an existing review
     *
     * @param reviewId ID of the review to update
     * @param rating   New rating value (1-5)
     * @param comment  New comment text
     * @param userId   ID of the user attempting to update (must be reviewer)
     * @return true if update was successful, false otherwise
     */
    public boolean updateReview(int reviewId, int rating, String comment, int userId) {
        if (dbManager == null) {
            System.err.println("DatabaseManager not initialized");
            return false;
        }

        // Validate rating range
        if (rating < 1 || rating > 5) {
            System.err.println("Rating must be between 1 and 5");
            return false;
        }

        // First check if the review exists and belongs to the user
        String checkSql = "SELECT reviewer_id FROM reviews WHERE id = ?";
        String updateSql = "UPDATE reviews SET rating = ?, comment = ? WHERE id = ? AND reviewer_id = ?";

        try (Connection conn = dbManager.getConnection()) {

            // Check ownership
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, reviewId);

                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (!rs.next()) {
                        System.err.println("Review not found");
                        return false;
                    }

                    int reviewerId = rs.getInt("reviewer_id");
                    if (reviewerId != userId) {
                        System.err.println("User not authorized to update this review");
                        return false;
                    }
                }
            }

            // Update the review
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setInt(1, rating);
                updateStmt.setString(2, comment);
                updateStmt.setInt(3, reviewId);
                updateStmt.setInt(4, userId);

                int affectedRows = updateStmt.executeUpdate();
                return affectedRows > 0;
            }

        } catch (Exception e) {
            System.err.println("Error updating review: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Delete a review
     *
     * @param reviewId ID of the review to delete
     * @param userId   ID of the user attempting to delete (must be reviewer)
     * @return true if deletion was successful, false otherwise
     */
    public boolean deleteReview(int reviewId, int userId) {
        if (dbManager == null) {
            System.err.println("DatabaseManager not initialized");
            return false;
        }

        // First check if the review exists and belongs to the user
        String checkSql = "SELECT reviewer_id FROM reviews WHERE id = ?";
        String deleteSql = "DELETE FROM reviews WHERE id = ? AND reviewer_id = ?";

        try (Connection conn = dbManager.getConnection()) {

            // Check ownership
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, reviewId);

                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (!rs.next()) {
                        System.err.println("Review not found");
                        return false;
                    }

                    int reviewerId = rs.getInt("reviewer_id");
                    if (reviewerId != userId) {
                        System.err.println("User not authorized to delete this review");
                        return false;
                    }
                }
            }

            // Delete the review
            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                deleteStmt.setInt(1, reviewId);
                deleteStmt.setInt(2, userId);

                int affectedRows = deleteStmt.executeUpdate();
                return affectedRows > 0;
            }

        } catch (Exception e) {
            System.err.println("Error deleting review: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Get all reviews for an event
     *
     * @param eventId ID of the event
     * @return List of reviews for the event
     */
    public List<Review> getReviewsByEvent(int eventId) {
        List<Review> reviews = new ArrayList<>();

        if (dbManager == null) {
            System.err.println("DatabaseManager not initialized");
            return reviews;
        }

        String sql = "SELECT * FROM reviews WHERE event_id = ? ORDER BY created_at DESC";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eventId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Review review = new Review();
                    review.setId(rs.getInt("id"));
                    review.setEventId(rs.getInt("event_id"));
                    review.setReviewerId(rs.getInt("reviewer_id"));
                    review.setRating(rs.getInt("rating"));
                    review.setComment(rs.getString("comment"));

                    Timestamp createdAtTs = rs.getTimestamp("created_at");
                    if (createdAtTs != null) {
                        review.setCreatedAt(createdAtTs.toLocalDateTime());
                    }

                    reviews.add(review);
                }
            }

        } catch (Exception e) {
            System.err.println("Error retrieving reviews for event: " + e.getMessage());
            e.printStackTrace();
        }

        return reviews;
    }

    /**
     * Get all reviews by a user
     *
     * @param userId ID of the user
     * @return List of reviews created by the user
     */
    public List<Review> getReviewsByUser(int userId) {
        List<Review> reviews = new ArrayList<>();

        if (dbManager == null) {
            System.err.println("DatabaseManager not initialized");
            return reviews;
        }

        String sql = "SELECT * FROM reviews WHERE reviewer_id = ? ORDER BY created_at DESC";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Review review = new Review();
                    review.setId(rs.getInt("id"));
                    review.setEventId(rs.getInt("event_id"));
                    review.setReviewerId(rs.getInt("reviewer_id"));
                    review.setRating(rs.getInt("rating"));
                    review.setComment(rs.getString("comment"));

                    Timestamp createdAtTs = rs.getTimestamp("created_at");
                    if (createdAtTs != null) {
                        review.setCreatedAt(createdAtTs.toLocalDateTime());
                    }

                    reviews.add(review);
                }
            }

        } catch (Exception e) {
            System.err.println("Error retrieving reviews for user: " + e.getMessage());
            e.printStackTrace();
        }

        return reviews;
    }

    /**
     * Calculate average rating for an event
     *
     * @param eventId ID of the event
     * @return Average rating value (1-5), or 0 if no ratings
     */
    public double getAverageRating(int eventId) {
        if (dbManager == null) {
            System.err.println("DatabaseManager not initialized");
            return 0.0;
        }

        String sql = "SELECT AVG(rating) as avg_rating FROM reviews WHERE event_id = ?";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eventId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    double avgRating = rs.getDouble("avg_rating");
                    // Round to 2 decimal places
                    return Math.round(avgRating * 100.0) / 100.0;
                }
            }

        } catch (Exception e) {
            System.err.println("Error calculating average rating: " + e.getMessage());
            e.printStackTrace();
        }

        return 0.0;
    }

    /**
     * Check if a user has already reviewed an event
     *
     * @param eventId ID of the event
     * @param userId  ID of the user
     * @return true if user has already reviewed the event, false otherwise
     */
    public boolean hasUserReviewed(int eventId, int userId) {
        if (dbManager == null) {
            System.err.println("DatabaseManager not initialized");
            return false;
        }

        String sql = "SELECT COUNT(*) FROM reviews WHERE event_id = ? AND reviewer_id = ?";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eventId);
            stmt.setInt(2, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (Exception e) {
            System.err.println("Error checking if user has reviewed: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Get the distribution of ratings for an event
     *
     * @param eventId ID of the event
     * @return Array with count of ratings [1-star, 2-star, 3-star, 4-star, 5-star]
     */
    public int[] getRatingDistribution(int eventId) {
        int[] distribution = new int[5]; // Index 0 = 1-star, Index 1 = 2-star, etc.

        if (dbManager == null) {
            System.err.println("DatabaseManager not initialized");
            return distribution;
        }

        String sql = "SELECT rating, COUNT(*) as count FROM reviews WHERE event_id = ? GROUP BY rating";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eventId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int rating = rs.getInt("rating");
                    int count = rs.getInt("count");

                    // Convert 1-5 rating to 0-4 array index
                    if (rating >= 1 && rating <= 5) {
                        distribution[rating - 1] = count;
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Error getting rating distribution: " + e.getMessage());
            e.printStackTrace();
        }

        return distribution;
    }

    /**
     * Get top users by review count or average rating
     *
     * @param limit         Maximum number of users to return
     * @param sortByAverage If true, sort by average rating; if false, sort by
     *                      review count
     * @return List of users sorted according to the specified criteria
     */
    public List<User> getTopReviewers(int limit, boolean sortByAverage) {
        List<User> topReviewers = new ArrayList<>();

        if (dbManager == null) {
            System.err.println("DatabaseManager not initialized");
            return topReviewers;
        }

        String sql;
        if (sortByAverage) {
            sql = "SELECT u.*, AVG(r.rating) as avg_rating, COUNT(r.id) as review_count " +
                    "FROM users u " +
                    "INNER JOIN reviews r ON u.id = r.reviewer_id " +
                    "GROUP BY u.id " +
                    "HAVING COUNT(r.id) >= 3 " + // Minimum 3 reviews to be considered
                    "ORDER BY avg_rating DESC, review_count DESC " +
                    "LIMIT ?";
        } else {
            sql = "SELECT u.*, COUNT(r.id) as review_count, AVG(r.rating) as avg_rating " +
                    "FROM users u " +
                    "INNER JOIN reviews r ON u.id = r.reviewer_id " +
                    "GROUP BY u.id " +
                    "ORDER BY review_count DESC, avg_rating DESC " +
                    "LIMIT ?";
        }

        try (Connection conn = dbManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, limit);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    User user = new User();
                    user.setId(rs.getInt("id"));
                    user.setUsername(rs.getString("username"));
                    user.setEmail(rs.getString("email"));
                    user.setFullName(rs.getString("full_name"));

                    topReviewers.add(user);
                }
            }

        } catch (Exception e) {
            System.err.println("Error getting top reviewers: " + e.getMessage());
            e.printStackTrace();
        }

        return topReviewers;
    }

    /**
     * Get the most highly rated events
     *
     * @param limit      Maximum number of events to return
     * @param minReviews Minimum number of reviews required
     * @return List of event IDs sorted by average rating
     */
    public List<Integer> getTopRatedEvents(int limit, int minReviews) {
        List<Integer> topEventIds = new ArrayList<>();

        if (dbManager == null) {
            System.err.println("DatabaseManager not initialized");
            return topEventIds;
        }

        String sql = "SELECT event_id, AVG(rating) as avg_rating, COUNT(*) as review_count " +
                "FROM reviews " +
                "GROUP BY event_id " +
                "HAVING COUNT(*) >= ? " +
                "ORDER BY avg_rating DESC, review_count DESC " +
                "LIMIT ?";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, minReviews);
            stmt.setInt(2, limit);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    topEventIds.add(rs.getInt("event_id"));
                }
            }

        } catch (Exception e) {
            System.err.println("Error getting top rated events: " + e.getMessage());
            e.printStackTrace();
        }
        return topEventIds;
    }

    /**
     * Get average rating for an organizer based on their events
     *
     * @param organizerId ID of the organizer (user who created events)
     * @return Average rating for the organizer's events
     */
    public double getOrganizerAverageRating(int organizerId) {
        if (dbManager == null) {
            System.err.println("DatabaseManager not initialized");
            return 0.0;
        }

        String sql = "SELECT AVG(r.rating) as avg_rating " +
                "FROM reviews r " +
                "INNER JOIN events e ON r.event_id = e.id " +
                "WHERE e.creator_id = ?";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, organizerId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    double avgRating = rs.getDouble("avg_rating");
                    return Math.round(avgRating * 100.0) / 100.0;
                }
            }

        } catch (Exception e) {
            System.err.println("Error calculating organizer average rating: " + e.getMessage());
            e.printStackTrace();
        }

        return 0.0;
    }

    /**
     * Get total number of reviews for an organizer's events
     *
     * @param organizerId ID of the organizer
     * @return Total number of reviews for organizer's events
     */
    public int getOrganizerReviewCount(int organizerId) {
        if (dbManager == null) {
            System.err.println("DatabaseManager not initialized");
            return 0;
        }

        String sql = "SELECT COUNT(*) as review_count " +
                "FROM reviews r " +
                "INNER JOIN events e ON r.event_id = e.id " +
                "WHERE e.creator_id = ?";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, organizerId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("review_count");
                }
            }

        } catch (Exception e) {
            System.err.println("Error getting organizer review count: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Get all reviews for an organizer's events
     *
     * @param organizerId ID of the organizer
     * @return List of reviews for organizer's events
     */
    public List<Review> getOrganizerReviews(int organizerId) {
        List<Review> reviews = new ArrayList<>();

        if (dbManager == null) {
            System.err.println("DatabaseManager not initialized");
            return reviews;
        }

        String sql = "SELECT r.* " +
                "FROM reviews r " +
                "INNER JOIN events e ON r.event_id = e.id " +
                "WHERE e.creator_id = ? " +
                "ORDER BY r.created_at DESC";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, organizerId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Review review = new Review();
                    review.setId(rs.getInt("id"));
                    review.setEventId(rs.getInt("event_id"));
                    review.setReviewerId(rs.getInt("reviewer_id"));
                    review.setRating(rs.getInt("rating"));
                    review.setComment(rs.getString("comment"));

                    Timestamp createdAtTs = rs.getTimestamp("created_at");
                    if (createdAtTs != null) {
                        review.setCreatedAt(createdAtTs.toLocalDateTime());
                    }

                    reviews.add(review);
                }
            }

        } catch (Exception e) {
            System.err.println("Error getting organizer reviews: " + e.getMessage());
            e.printStackTrace();
        }

        return reviews;
    }
}
