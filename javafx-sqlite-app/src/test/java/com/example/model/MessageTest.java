package com.example.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class MessageTest {

    @Test
    void testConstructorWithSenderIdAndContent() {
        Message message = new Message(1, "Hello, World!");
        assertEquals(1, message.getSenderId());
        assertEquals("Hello, World!", message.getContent());
        assertNotNull(message.getSentAt());
    }

    @Test
    void testConstructorWithSenderIdReceiverIdAndContent() {
        Message message = new Message(1, 2, "Direct message");
        assertEquals(1, message.getSenderId());
        assertEquals(2, message.getReceiverId());
        assertEquals("Direct message", message.getContent());
        assertNotNull(message.getSentAt());
    }

    @Test
    void testConstructorWithSenderIdReceiverIdEventIdAndContent() {
        Message message = new Message(1, 2, 3, "Group message");
        assertEquals(1, message.getSenderId());
        assertEquals(2, message.getReceiverId());
        assertEquals(3, message.getEventId());
        assertEquals("Group message", message.getContent());
        assertNotNull(message.getSentAt());
    }

    @Test
    void testMarkAsRead() {
        Message message = new Message(1, "Test message");
        message.markAsRead();
        assertTrue(message.isRead());
        assertNotNull(message.getReadAt());
    }

    @Test
    void testIsDirectMessage() {
        Message message = new Message(1, 2, "Direct message");
        assertTrue(message.isDirectMessage());
        assertFalse(message.isGroupMessage());
    }

    @Test
    void testIsGroupMessage() {
        Message message = new Message(1, null, 3, "Group message");
        assertTrue(message.isGroupMessage());
        assertFalse(message.isDirectMessage());
    }

    @Test
    void testToString() {
        Message message = new Message(1, "Test message");
        message.setId(100);
        String expected = "Message [id=100, from=1, to=null, content=Test message, sent=" + message.getSentAt() + "]";
        assertEquals(expected, message.toString());
    }
}
