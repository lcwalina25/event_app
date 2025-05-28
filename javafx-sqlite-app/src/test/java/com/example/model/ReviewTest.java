package com.example.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ReviewTest {

    @Test
    void testConstructorWithEventIdReviewerIdAndRating() {
        Review review = new Review(1, 2, 4);
        assertEquals(1, review.getEventId());
        assertEquals(2, review.getReviewerId());
        assertEquals(4, review.getRating());
        assertNotNull(review.getCreatedAt());
    }

    @Test
    void testConstructorWithEventIdReviewerIdRatingAndComment() {
        Review review = new Review(1, 2, 5, "Great event!");
        assertEquals(1, review.getEventId());
        assertEquals(2, review.getReviewerId());
        assertEquals(5, review.getRating());
        assertEquals("Great event!", review.getComment());
        assertNotNull(review.getCreatedAt());
    }

    @Test
    void testSetRatingWithValidValue() {
        Review review = new Review();
        review.setRating(3);
        assertEquals(3, review.getRating());
    }

    @Test
    void testSetRatingWithInvalidValue() {
        Review review = new Review();
        review.setRating(0);
        assertEquals(1, review.getRating(), "Rating should default to 1 if below range");

        review.setRating(6);
        assertEquals(5, review.getRating(), "Rating should default to 5 if above range");
    }

    @Test
    void testGetStarRating() {
        Review review = new Review();
        review.setRating(3);
        assertEquals("★★★☆☆", review.getStarRating());
    }

    @Test
    void testToString() {
        Review review = new Review(1, 2, 4, "Good event");
        review.setId(100);
        String expected = "Review [id=100, event=1, rating=★★★★☆, reviewer=2, created=" + review.getCreatedAt() + "]";
        assertEquals(expected, review.toString());
    }
}
