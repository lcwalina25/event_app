package com.example.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class NotificationTest {

    @Test
    void testConstructorWithUserIdTypeAndContent() {
        Notification notification = new Notification(1, Notification.TYPE_EVENT_INVITE, "You are invited!");
        assertEquals(1, notification.getUserId());
        assertEquals(Notification.TYPE_EVENT_INVITE, notification.getType());
        assertEquals("You are invited!", notification.getContent());
        assertFalse(notification.isRead());
        assertNotNull(notification.getCreatedAt());
    }

    @Test
    void testConstructorWithUserIdTypeContentAndRelatedId() {
        Notification notification = new Notification(2, Notification.TYPE_FRIEND_REQUEST, "Friend request received", 100);
        assertEquals(2, notification.getUserId());
        assertEquals(Notification.TYPE_FRIEND_REQUEST, notification.getType());
        assertEquals("Friend request received", notification.getContent());
        assertEquals(100, notification.getRelatedId());
        assertFalse(notification.isRead());
        assertNotNull(notification.getCreatedAt());
    }

    @Test
    void testMarkAsRead() {
        Notification notification = new Notification();
        notification.markAsRead();
        assertTrue(notification.isRead());
    }

    @Test
    void testIsEventRelated() {
        Notification notification = new Notification();
        notification.setType(Notification.TYPE_EVENT_INVITE);
        assertTrue(notification.isEventRelated());

        notification.setType(Notification.TYPE_FRIEND_REQUEST);
        assertFalse(notification.isEventRelated());
    }

    @Test
    void testIsFriendRelated() {
        Notification notification = new Notification();
        notification.setType(Notification.TYPE_FRIEND_REQUEST);
        assertTrue(notification.isFriendRelated());

        notification.setType(Notification.TYPE_EVENT_INVITE);
        assertFalse(notification.isFriendRelated());
    }
}
