package com.example.service;

import com.example.DatabaseManager;
import com.example.model.Event;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EventServiceTest {

    private EventService eventService;
    private DatabaseManager mockDatabaseManager;

    @BeforeEach
    void setUp() {
        mockDatabaseManager = mock(DatabaseManager.class);
        eventService = new EventService(mockDatabaseManager);
    }

    @Test
    void testCreateEventWithValidInput() {
        Event event = eventService.createEvent(
                "Football Match",
                "Friendly match",
                "Football",
                "Intermediate",
                1,
                "City Stadium",
                52.2297,
                21.0122,
                LocalDateTime.of(2025, 6, 1, 10, 0),
                0.0,
                10
        );
        assertNull(event, "Event should be null because database operations are mocked");
    }

    @Test
    void testGetEventById() {
        Event event = eventService.getEventById(1);
        assertNull(event, "Event should be null because database operations are mocked");
    }

    @Test
    void testDeleteEvent() {
        boolean result = eventService.deleteEvent(1, 1);
        assertFalse(result, "Delete operation should fail because database operations are mocked");
    }

    @Test
    void testJoinEvent() {
        boolean result = eventService.joinEvent(1, 2);
        assertFalse(result, "Join operation should fail because database operations are mocked");
    }

    @Test
    void testLeaveEvent() {
        boolean result = eventService.leaveEvent(1, 2);
        assertFalse(result, "Leave operation should fail because database operations are mocked");
    }
}
