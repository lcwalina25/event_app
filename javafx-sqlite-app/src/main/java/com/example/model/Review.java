package com.example.model;

import java.time.LocalDateTime;

/**
 * Represents a review for an event.
 * This class is part of Dominik's module for reviews and ratings.
 */
public class Review {
    private int id;
    private int eventId;
    private int reviewerId;
    private int rating; // 1-5 stars
    private String comment;
    private LocalDateTime createdAt;
    
    // In-memory references (not stored directly in DB)
    private Event event;
    private User reviewer;
    
    // Constructors
    public Review() {
    }
    
    public Review(int eventId, int reviewerId, int rating) {
        this.eventId = eventId;
        this.reviewerId = reviewerId;
        this.rating = validateRating(rating);
        this.createdAt = LocalDateTime.now();
    }
    
    public Review(int eventId, int reviewerId, int rating, String comment) {
        this.eventId = eventId;
        this.reviewerId = reviewerId;
        this.rating = validateRating(rating);
        this.comment = comment;
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getEventId() {
        return eventId;
    }
    
    public void setEventId(int eventId) {
        this.eventId = eventId;
    }
    
    public int getReviewerId() {
        return reviewerId;
    }
    
    public void setReviewerId(int reviewerId) {
        this.reviewerId = reviewerId;
    }
    
    public int getRating() {
        return rating;
    }
    
    public void setRating(int rating) {
        this.rating = validateRating(rating);
    }
    
    public String getComment() {
        return comment;
    }
    
    public void setComment(String comment) {
        this.comment = comment;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public Event getEvent() {
        return event;
    }
    
    public void setEvent(Event event) {
        this.event = event;
        if (event != null) {
            this.eventId = event.getId();
        }
    }
    
    public User getReviewer() {
        return reviewer;
    }
    
    public void setReviewer(User reviewer) {
        this.reviewer = reviewer;
        if (reviewer != null) {
            this.reviewerId = reviewer.getId();
        }
    }
    
    /**
     * Ensures the rating is between 1 and 5
     * @param rating The input rating
     * @return A valid rating between 1 and 5
     */
    private int validateRating(int rating) {
        if (rating < 1) return 1;
        if (rating > 5) return 5;
        return rating;
    }
    
    /**
     * Get a text representation of the star rating
     * @return String with stars (e.g. "★★★☆☆" for 3/5)
     */
    public String getStarRating() {
        StringBuilder stars = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            stars.append(i <= rating ? "★" : "☆");
        }
        return stars.toString();
    }
    
    @Override
    public String toString() {
        return "Review [id=" + id + ", event=" + eventId + ", rating=" + getStarRating() + 
               ", reviewer=" + reviewerId + ", created=" + createdAt + "]";
    }
    
    // TODO: Implement additional methods for review management
    // This will be part of Dominik's module
}
