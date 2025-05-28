package com.example.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class EventTest {

    @Test
    void testConstructorWithTitleSportTypeCreatorIdAndEventDate() {
        LocalDateTime eventDate = LocalDateTime.of(2025, 6, 1, 10, 0);
        Event event = new Event("Football Match", "Football", 1, eventDate);
        assertEquals("Football Match", event.getTitle());
        assertEquals("Football", event.getSportType());
        assertEquals(1, event.getCreatorId());
        assertEquals(eventDate, event.getEventDate());
        assertNotNull(event.getParticipants());
        assertTrue(event.getParticipants().isEmpty());
    }

    @Test
    void testAddParticipant() {
        Event event = new Event();
        User user = new User();
        user.setId(1);
        event.addParticipant(user);
        assertEquals(1, event.getParticipantCount());
        assertTrue(event.getParticipants().contains(user));
    }

    @Test
    void testRemoveParticipant() {
        Event event = new Event();
        User user = new User();
        user.setId(1);
        event.addParticipant(user);
        assertTrue(event.removeParticipant(user));
        assertEquals(0, event.getParticipantCount());
    }

    @Test
    void testHasSpace() {
        Event event = new Event();
        event.setMaxParticipants(2);
        User user1 = new User();
        user1.setId(1);
        User user2 = new User();
        user2.setId(2);
        event.addParticipant(user1);
        assertTrue(event.hasSpace());
        event.addParticipant(user2);
        assertFalse(event.hasSpace());
    }

    @Test
    void testToString() {
        Event event = new Event("Basketball Game", "Basketball", 2, LocalDateTime.of(2025, 6, 1, 15, 0));
        event.setId(100);
        event.setLocationName("Sports Arena");
        String expected = "Event [id=100, title=Basketball Game, sportType=Basketball, location=Sports Arena, date=2025-06-01T15:00]";
        assertEquals(expected, event.toString());
    }
}
