package com.example.service;

import com.example.DatabaseManager;
import com.example.model.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ChatServiceTest {

    private ChatService chatService;
    private DatabaseManager mockDatabaseManager;

    @BeforeEach
    void setUp() {
        mockDatabaseManager = mock(DatabaseManager.class);
        chatService = new ChatService(mockDatabaseManager);
    }

    @Test
    void testSendDirectMessageWithValidInput() {
        Message message = chatService.sendDirectMessage(1, 2, "Hello!");
        assertNull(message, "Message should be null because database operations are mocked");
    }

    @Test
    void testSendDirectMessageWithEmptyContent() {
        Message message = chatService.sendDirectMessage(1, 2, "   ");
        assertNull(message, "Message should be null for empty content");
    }

    @Test
    void testGetDirectMessages() {
        List<Message> messages = chatService.getDirectMessages(1, 2, 10, 0);
        assertNotNull(messages, "Messages list should not be null");
        assertTrue(messages.isEmpty(), "Messages list should be empty because database operations are mocked");
    }
}
