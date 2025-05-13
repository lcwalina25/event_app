package com.example.service;

import java.util.List;
import com.example.model.Event;

/**
 * Service for map integration and geolocation operations.
 * This class is part of Dominik's module for map integration.
 */
public class MapService {

    // Constants for default map settings
    public static final double DEFAULT_LATITUDE = 52.2297; // Warsaw, Poland
    public static final double DEFAULT_LONGITUDE = 21.0122; // Warsaw, Poland
    public static final double DEFAULT_ZOOM_LEVEL = 12.0;
    public static final double DEFAULT_SEARCH_RADIUS_KM = 10.0;

    /**
     * Initialize the map view with default settings
     *
     * @return HTML/JavaScript content for the map
     */
    public String initializeMap() {
        return initializeMapAtLocation(DEFAULT_LATITUDE, DEFAULT_LONGITUDE, DEFAULT_ZOOM_LEVEL);
    }

    /**
     * Initialize map centered at a specific location
     *
     * @param latitude  Center latitude
     * @param longitude Center longitude
     * @param zoomLevel
     * @return HTML/JavaScript content for the map
     */
    public String initializeMapAtLocation(double latitude, double longitude, double zoomLevel) {
        try {
            // Load main_map.html for all map functionality
            String htmlTemplate = new String(
                    getClass().getResourceAsStream("/main_map.html").readAllBytes());
            
            // Initialize map with direct JavaScript function call
            String mapScript = "<script>\n" +
                               "window.onload = function() {\n" +
                               "  initMap();\n" +
                               "  setMapLocation(" + latitude + ", " + longitude + ", " + zoomLevel + ", \"Selected location\");\n" +
                               "  setViewMode(); // Set to view mode by default\n" +
                               "};\n" +
                               "</script>";
            
            // Add initialization script before closing body tag
            htmlTemplate = htmlTemplate.replace("</body>", mapScript + "\n</body>");
            
            return htmlTemplate;
        } catch (Exception e) {
            e.printStackTrace();
            return "<html><body><div style=\"padding: 20px; background-color: #f8d7da; color: #721c24; border: 1px solid #f5c6cb; border-radius: 5px; font-family: Arial, sans-serif;\">" +
                   "<h3 style=\"margin-top: 0;\">Map Loading Error</h3>" +
                   "<p>" + e.getMessage() + "</p>" +
                   "<p>Please check if the main_map.html resource file exists in the resources directory.</p>" +
                   "</div></body></html>";
        }
    }

    /**
     * Add event markers to the map
     *
     * @param events List of events to display as markers
     * @return Updated HTML/JavaScript content for the map with markers
     */
    public String addEventMarkersToMap(List<Event> events) {
        try {
            // Load main_map.html as base
            String htmlTemplate = new String(
                    getClass().getResourceAsStream("/main_map.html").readAllBytes());
            
            // Generate JS for adding markers
            StringBuilder markersScript = new StringBuilder();
            markersScript.append("<script>\n");
            markersScript.append("window.onload = function() {\n");
            markersScript.append("  initMap();\n");
            markersScript.append("  setViewMode();\n");
            
            // Calculate center of events or use default
            double centerLat = DEFAULT_LATITUDE;
            double centerLng = DEFAULT_LONGITUDE;
            double centerZoom = DEFAULT_ZOOM_LEVEL;
            
            if (events != null && !events.isEmpty()) {
                // Center on first event by default
                centerLat = events.get(0).getLatitude();
                centerLng = events.get(0).getLongitude();
            }
            
            // Set map center
            markersScript.append("  map.setView([" + centerLat + ", " + centerLng + "], " + centerZoom + ");\n");
            
            // Add markers for all events
            if (events != null) {
                for (Event event : events) {
                    markersScript.append("  var marker = L.marker([" + event.getLatitude() + ", " + 
                            event.getLongitude() + "]).addTo(map);\n");
                    
                    // Create popup content with event details
                    String popupContent = event.getTitle().replace("'", "\\'").replace("\"", "\\\"") + 
                            "<br>" + event.getLocationName().replace("'", "\\'").replace("\"", "\\\"") +
                            "<br>" + event.getSportType() + " - " + event.getSkillLevel();
                    
                    markersScript.append("  marker.bindPopup('" + popupContent + "');\n");
                }
            }
            
            markersScript.append("};\n");
            markersScript.append("</script>");
            
            // Add markers script to HTML before closing body tag
            htmlTemplate = htmlTemplate.replace("</body>", markersScript.toString() + "\n</body>");
            
            return htmlTemplate;
        } catch (Exception e) {
            e.printStackTrace();
            return "<html><body><div style=\"padding: 20px; background-color: #f8d7da; color: #721c24; border: 1px solid #f5c6cb; border-radius: 5px; font-family: Arial, sans-serif;\">" +
                   "<h3 style=\"margin-top: 0;\">Map Loading Error</h3>" +
                   "<p>" + e.getMessage() + "</p>" +
                   "<p>Failed to load map with event markers.</p>" +
                   "</div></body></html>";
        }
    }

    /**
     * Calculate distance between two geographic points in kilometers
     *
     * @param lat1 First point latitude
     * @param lon1 First point longitude
     * @param lat2 Second point latitude
     * @param lon2 Second point longitude
     * @return Distance in kilometers
     */
    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int EARTH_RADIUS_KM = 6371; // Earth's radius in kilometers

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                        * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }

    /**
     * Geocode an address to get coordinates
     *
     * @param address The address to geocode
     * @return double array with [latitude, longitude]
     */
    public double[] geocodeAddress(String address) {
        // TODO: Implement geocoding (address to coordinates)
        // This will use OpenStreetMap Nominatim API

        return new double[] { DEFAULT_LATITUDE, DEFAULT_LONGITUDE }; // Placeholder
    }

    /**
     * Reverse geocode coordinates to get address
     *
     * @param latitude  Latitude
     * @param longitude Longitude
     * @return Address as string
     */
    public String reverseGeocode(double latitude, double longitude) {
        // TODO: Implement reverse geocoding (coordinates to address)
        // This will use OpenStreetMap Nominatim API

        return "Unknown Address"; // Placeholder
    }

    /**
     * Export event to calendar format (iCal)
     *
     * @param event The event to export
     * @return String with iCal format data
     */
    public String exportToCalendar(Event event) {
        // TODO: Implement calendar export functionality

        StringBuilder iCal = new StringBuilder();
        iCal.append("BEGIN:VCALENDAR\n");
        iCal.append("VERSION:2.0\n");
        iCal.append("PRODID:-//Sports Events App//EN\n");
        iCal.append("BEGIN:VEVENT\n");
        // TODO: Add proper event details in iCal format
        iCal.append("SUMMARY:").append(event.getTitle()).append("\n");
        iCal.append("END:VEVENT\n");
        iCal.append("END:VCALENDAR");

        return iCal.toString();
    }

    /**
     * Get directions URL to an event location
     *
     * @param startLat Starting latitude
     * @param startLon Starting longitude
     * @param endLat   Ending latitude
     * @param endLon   Ending longitude
     * @param mode     Transportation mode ("driving", "walking", "bicycling", "transit")
     * @return URL for directions
     */
    public String getDirections(double startLat, double startLon,
            double endLat, double endLon, String mode) {
        // Generate OpenStreetMap directions URL
        return "https://www.openstreetmap.org/directions?from=" + 
               startLat + "," + startLon + "&to=" + endLat + "," + endLon;
    }

    /**
     * Generate OpenStreetMap URL for a single location (to open in browser)
     *
     * @param latitude  Latitude
     * @param longitude Longitude
     * @return OpenStreetMap URL
     */
    public String getMapUrl(double latitude, double longitude) {
        return "https://www.openstreetmap.org/?mlat=" + latitude + "&mlon=" + longitude + "&zoom=15";
    }
}
