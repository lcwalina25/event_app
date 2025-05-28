package com.example.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MapServiceTest {

    @Test
    void testInitializeMap() {
        MapService mapService = new MapService();
        String result = mapService.initializeMap();
        assertNotNull(result, "Map initialization should return non-null HTML content");
        assertTrue(result.contains("initMap"), "HTML content should include map initialization script");
    }

    @Test
    void testCalculateDistance() {
        MapService mapService = new MapService();
        double distance = mapService.calculateDistance(52.2297, 21.0122, 50.0647, 19.9450); // Warsaw to Krakow
        assertTrue(distance > 0, "Distance should be greater than 0");
        assertEquals(252, Math.round(distance), "Distance between Warsaw and Krakow should be approximately 252 km");
    }
}
