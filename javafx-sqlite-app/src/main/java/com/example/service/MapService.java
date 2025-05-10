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

    private String googleMapsApiKey = "";

    /**
     * Set Google Maps API key.
     *
     * @param apiKey Google Maps API key
     */
    public void setGoogleMapsApiKey(String apiKey) {
        this.googleMapsApiKey = apiKey;
    }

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
            if (googleMapsApiKey == null || googleMapsApiKey.isEmpty()) {
                return "<html><body><div style=\"padding: 20px; background-color: #f8d7da; color: #721c24; border: 1px solid #f5c6cb; border-radius: 5px; font-family: Arial, sans-serif;\">"
                        +
                        "<h3 style=\"margin-top: 0;\">Google Maps API Key Required</h3>" +
                        "<p>You need to set a valid Google Maps API key.</p>" +
                        "<p>1. Go to <a href='https://console.cloud.google.com/'>Google Cloud Console</a></p>" +
                        "<p>2. Create a project and enable the Maps JavaScript API</p>" +
                        "<p>3. Create an API key and restrict it to the Maps JavaScript API</p>" +
                        "<p>4. Replace the example API key in the code</p>" +
                        "</div></body></html>";
            }

            String htmlTemplate = new String(
                    getClass().getResourceAsStream("/google_map.html").readAllBytes());
            htmlTemplate = htmlTemplate.replace("% LATITUDE %", String.valueOf(latitude));
            htmlTemplate = htmlTemplate.replace("% LONGITUDE %", String.valueOf(longitude));
            htmlTemplate = htmlTemplate.replace("% ZOOM_LEVEL %", String.valueOf((int) zoomLevel));
            htmlTemplate = htmlTemplate.replace("%API_KEY%", googleMapsApiKey);
            return htmlTemplate;
        } catch (Exception e) {
            e.printStackTrace();
            return "<html><body><div style=\"padding: 20px; background-color: #f8d7da; color: #721c24; border: 1px solid #f5c6cb; border-radius: 5px; font-family: Arial, sans-serif;\">"
                    +
                    "<h3 style=\"margin-top: 0;\">Map Loading Error</h3>" +
                    "<p>" + e.getMessage() + "</p>" +
                    "<p>Please check if the google_map.html resource file exists in the resources directory.</p>" +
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
            if (googleMapsApiKey == null || googleMapsApiKey.isEmpty()) {
                return "<html><body><div style=\"padding: 20px; background-color: #f8d7da; color: #721c24; border: 1px solid #f5c6cb; border-radius: 5px; font-family: Arial, sans-serif;\">"
                        +
                        "<h3 style=\"margin-top: 0;\">Google Maps API Key Required</h3>" +
                        "<p>You need to set a valid Google Maps API key.</p>" +
                        "<p>1. Go to <a href='https://console.cloud.google.com/'>Google Cloud Console</a></p>" +
                        "<p>2. Create a project and enable the Maps JavaScript API</p>" +
                        "<p>3. Create an API key and restrict it to the Maps JavaScript API</p>" +
                        "<p>4. Replace the example API key in the code</p>" +
                        "</div></body></html>";
            }

            String htmlTemplate = new String(
                    getClass().getResourceAsStream("/google_map.html").readAllBytes());
            htmlTemplate = htmlTemplate.replace("% LATITUDE %", String.valueOf(DEFAULT_LATITUDE));
            htmlTemplate = htmlTemplate.replace("% LONGITUDE %", String.valueOf(DEFAULT_LONGITUDE));
            htmlTemplate = htmlTemplate.replace("% ZOOM_LEVEL %", String.valueOf((int) DEFAULT_ZOOM_LEVEL));
            htmlTemplate = htmlTemplate.replace("%API_KEY%", googleMapsApiKey);

            // Generate JS for markers
            StringBuilder markersJs = new StringBuilder();
            markersJs.append("function initMap() {\n");
            markersJs.append("    var center = { lat: parseFloat(\"" + DEFAULT_LATITUDE + "\"), lng: parseFloat(\""
                    + DEFAULT_LONGITUDE + "\") };\n");
            markersJs.append("    var map = new google.maps.Map(document.getElementById('map'), {\n");
            markersJs.append("        zoom: parseInt(\"" + (int) DEFAULT_ZOOM_LEVEL + "\"),\n");
            markersJs.append("        center: center\n");
            markersJs.append("    });\n");
            for (Event event : events) {
                markersJs.append("    var marker = new google.maps.Marker({\n");
                markersJs.append(
                        "        position: { lat: " + event.getLatitude() + ", lng: " + event.getLongitude() + " },\n");
                markersJs.append("        map: map,\n");
                markersJs.append("        title: \"" + event.getTitle().replace("\"", "\\\"") + "\"\n");
                markersJs.append("    });\n");
                markersJs.append("    var infowindow = new google.maps.InfoWindow({\n");
                markersJs.append("        content: '<b>" + event.getTitle().replace("'", "\\'").replace("\"", "\\\"")
                        + "</b><br/>" +
                        event.getLocationName().replace("'", "\\'").replace("\"", "\\\"") + "'\n");
                markersJs.append("    });\n");
                markersJs.append("    marker.addListener('click', function() { infowindow.open(map, marker); });\n");
            }
            markersJs.append("}\n");

            // Replace the original initMap function in the template
            htmlTemplate = htmlTemplate.replaceFirst(
                    "function initMap\\(\\) \\{[\\s\\S]*?\\}",
                    markersJs.toString());

            return htmlTemplate;
        } catch (Exception e) {
            e.printStackTrace();
            return "<html><body><div style=\"padding: 20px; background-color: #f8d7da; color: #721c24; border: 1px solid #f5c6cb; border-radius: 5px; font-family: Arial, sans-serif;\">"
                    +
                    "<h3 style=\"margin-top: 0;\">Map Loading Error</h3>" +
                    "<p>" + e.getMessage() + "</p>" +
                    "<p>Please check if the google_map.html resource file exists in the resources directory.</p>" +
                    "</div></body></html>";
        }
    }

    /**
     * Calculate distance between two geographic points in kilometers
     *
     * @param lat1
     * @param lon1
     * @param lat2
     * @param lon2
     * @return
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
     * Get the user's current location
     *
     * @return
     */
    public double[] getCurrentLocation() {
        // TODO: Implement geolocation to get user's current position
        // This will be implemented by Dominik

        // Placeholder - return default location (Warsaw)
        return new double[] { DEFAULT_LATITUDE, DEFAULT_LONGITUDE };
    }

    /**
     * Geocode an address to get coordinates
     *
     * @param address The address to geocode
     * @return double array with [latitude, longitude]
     */
    public double[] geocodeAddress(String address) {
        // TODO: Implement geocoding (address to coordinates)
        // This will be implemented by Dominik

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
        // This will be implemented by Dominik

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
        // This will be implemented by Dominik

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
     * Get directions between two points
     *
     * @param startLat Starting latitude
     * @param startLon Starting longitude
     * @param endLat   Ending latitude
     * @param endLon   Ending longitude
     * @param mode     Transportation mode ("driving", "walking", "bicycling",
     *                 "transit")
     * @return URL or HTML content for directions
     */
    public String getDirections(double startLat, double startLon,
            double endLat, double endLon, String mode) {
        // Generates a Google Maps directions URL for browser
        String url = "https://www.google.com/maps/dir/?api=1"
                + "&origin=" + startLat + "," + startLon
                + "&destination=" + endLat + "," + endLon
                + "&travelmode=" + mode;
        return url;
    }

    /**
     * Generate Google Maps URL for a single location (to open in browser)
     *
     * @param latitude  Latitude
     * @param longitude Longitude
     * @return Google Maps URL
     */
    public String getGoogleMapsUrl(double latitude, double longitude) {
        return "https://www.google.com/maps/search/?api=1&query=" + latitude + "," + longitude;
    }
}
