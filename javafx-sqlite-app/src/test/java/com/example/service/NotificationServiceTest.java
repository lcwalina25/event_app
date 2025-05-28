package com.example.service;

import com.example.DatabaseManager;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NotificationServiceTest {

    @Test
    void testInitialization() {
        DatabaseManager mockDatabaseManager = mock(DatabaseManager.class);
        NotificationService notificationService = new NotificationService(mockDatabaseManager);
        assertNotNull(notificationService, "NotificationService should be initialized successfully");
    }
}
