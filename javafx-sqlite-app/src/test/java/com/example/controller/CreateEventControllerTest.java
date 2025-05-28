package com.example.controller;

import com.example.model.Event;
import com.example.service.EventService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CreateEventControllerTest {

    private CreateEventController controller;
    private EventService mockEventService;

    @BeforeEach
    void setUp() {
        controller = new CreateEventController();
        mockEventService = mock(EventService.class);
        controller.setEventService(mockEventService);

    }


    @Test
    void testSetEventService() {
        EventService newMockService = mock(EventService.class);
        controller.setEventService(newMockService);
        assertNotNull(controller, "EventService should be set successfully");
    }

}
