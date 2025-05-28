package com.example.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.example.model.Event;
import com.example.model.User;
import com.example.model.Review;

/**
 * Service for event management operations.
 * This class is part of Michał's module for event creation, search, and
 * joining.
 */
public class EventService {
    private final com.example.DatabaseManager dbManager;

    public EventService(com.example.DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    /**
     * Create a new event
     *
     * @param title           Event title
     * @param description     Event description
     * @param sportType       Type of sport
     * @param skillLevel      Required skill level
     * @param creatorId       ID of user creating the event
     * @param locationName    Name of location
     * @param latitude        Latitude coordinate
     * @param longitude       Longitude coordinate
     * @param eventDate       Date and time of the event
     * @param price           Price to participate (0 for free)
     * @param maxParticipants Maximum number of participants (0 for unlimited)
     * @return The created Event if successful, null otherwise
     */
    public Event createEvent(String title, String description, String sportType,
            String skillLevel, int creatorId, String locationName,
            double latitude, double longitude, LocalDateTime eventDate,
            double price, int maxParticipants) {
        Event event = null;
        String sql = "INSERT INTO events (title, description, sport_type, skill_level, creator_id, location_name, latitude, longitude, event_date, price, max_participants, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
        try (java.sql.PreparedStatement stmt = this.dbManager.getConnection().prepareStatement(sql,
                java.sql.Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, title);
            stmt.setString(2, description);
            stmt.setString(3, sportType);
            stmt.setString(4, skillLevel);
            stmt.setInt(5, creatorId);
            stmt.setString(6, locationName);
            stmt.setDouble(7, latitude);
            stmt.setDouble(8, longitude);
            if (eventDate != null) {
                stmt.setTimestamp(9, java.sql.Timestamp.valueOf(eventDate));
            } else {
                stmt.setNull(9, java.sql.Types.TIMESTAMP);
            }
            stmt.setDouble(10, price);
            stmt.setInt(11, maxParticipants);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (java.sql.ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int eventId = generatedKeys.getInt(1);
                        event = new Event();
                        event.setId(eventId);
                        event.setTitle(title);
                        event.setDescription(description);
                        event.setSportType(sportType);
                        event.setSkillLevel(skillLevel);
                        event.setCreatorId(creatorId);
                        event.setLocationName(locationName);
                        event.setLatitude(latitude);
                        event.setLongitude(longitude);
                        event.setEventDate(eventDate);
                        event.setPrice(price);
                        event.setMaxParticipants(maxParticipants);
                        event.setCreatedAt(java.time.LocalDateTime.now());

                        // Automatically add creator as a participant
                        addParticipant(eventId, creatorId);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return event;
    }

    /**
     * Get an event by its ID
     *
     * @param eventId The event ID
     * @return The Event object if found, null otherwise
     */
    public Event getEventById(int eventId) {
        Event event = null;
        String sql = "SELECT * FROM events WHERE id = ?";
        try (java.sql.PreparedStatement stmt = dbManager.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, eventId);
            try (java.sql.ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    event = new Event();
                    event.setId(rs.getInt("id"));
                    event.setTitle(rs.getString("title"));
                    event.setDescription(rs.getString("description"));
                    event.setSportType(rs.getString("sport_type"));
                    event.setSkillLevel(rs.getString("skill_level"));
                    event.setCreatorId(rs.getInt("creator_id"));
                    event.setLocationName(rs.getString("location_name"));
                    event.setLatitude(rs.getDouble("latitude"));
                    event.setLongitude(rs.getDouble("longitude"));
                    java.sql.Timestamp eventDateTs = rs.getTimestamp("event_date");
                    if (eventDateTs != null) {
                        event.setEventDate(eventDateTs.toLocalDateTime());
                    }
                    event.setPrice(rs.getDouble("price"));
                    event.setMaxParticipants(rs.getInt("max_participants"));
                    java.sql.Timestamp createdAtTs = rs.getTimestamp("created_at");
                    if (createdAtTs != null) {
                        event.setCreatedAt(createdAtTs.toLocalDateTime());
                    }

                    // Load participants
                    List<User> participants = getEventParticipants(eventId);
                    event.setParticipants(participants);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return event;
    }

    /**
     * Update an existing event
     *
     * @param eventId         ID of the event to update
     * @param title           New title (or null for no change)
     * @param description     New description (or null for no change)
     * @param eventDate       New date (or null for no change)
     * @param locationName    New location name (or null for no change)
     * @param latitude        New latitude (or -1 for no change)
     * @param longitude       New longitude (or -1 for no change)
     * @param price           New price (or -1 for no change)
     * @param maxParticipants New max participants (or -1 for no change)
     * @return true if update was successful, false otherwise
     */
    public boolean updateEvent(int eventId, String title, String description,
            LocalDateTime eventDate, String locationName,
            double latitude, double longitude,
            double price, int maxParticipants) {
        StringBuilder sql = new StringBuilder("UPDATE events SET ");
        boolean first = true;
        if (title != null) {
            sql.append("title = ?");
            first = false;
        }
        if (description != null) {
            if (!first)
                sql.append(", ");
            sql.append("description = ?");
            first = false;
        }
        if (eventDate != null) {
            if (!first)
                sql.append(", ");
            sql.append("event_date = ?");
            first = false;
        }
        if (locationName != null) {
            if (!first)
                sql.append(", ");
            sql.append("location_name = ?");
            first = false;
        }
        if (latitude != -1) {
            if (!first)
                sql.append(", ");
            sql.append("latitude = ?");
            first = false;
        }
        if (longitude != -1) {
            if (!first)
                sql.append(", ");
            sql.append("longitude = ?");
            first = false;
        }
        if (price != -1) {
            if (!first)
                sql.append(", ");
            sql.append("price = ?");
            first = false;
        }
        if (maxParticipants != -1) {
            if (!first)
                sql.append(", ");
            sql.append("max_participants = ?");
        }
        sql.append(" WHERE id = ?");
        try (java.sql.PreparedStatement stmt = dbManager.getConnection().prepareStatement(sql.toString())) {
            int idx = 1;
            if (title != null)
                stmt.setString(idx++, title);
            if (description != null)
                stmt.setString(idx++, description);
            if (eventDate != null)
                stmt.setString(idx++, eventDate.toString());
            if (locationName != null)
                stmt.setString(idx++, locationName);
            if (latitude != -1)
                stmt.setDouble(idx++, latitude);
            if (longitude != -1)
                stmt.setDouble(idx++, longitude);
            if (price != -1)
                stmt.setDouble(idx++, price);
            if (maxParticipants != -1)
                stmt.setInt(idx++, maxParticipants);
            stmt.setInt(idx, eventId);
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Delete an event
     *
     * @param eventId ID of the event to delete
     * @param userId  ID of the user attempting to delete (must be creator)
     * @return true if deletion was successful, false otherwise
     */
    public boolean deleteEvent(int eventId, int userId) {
        String checkSql = "SELECT creator_id FROM events WHERE id = ?";
        String deleteSql = "DELETE FROM events WHERE id = ?";
        try (java.sql.PreparedStatement checkStmt = dbManager.getConnection().prepareStatement(checkSql)) {
            checkStmt.setInt(1, eventId);
            try (java.sql.ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt("creator_id") == userId) {
                    try (java.sql.PreparedStatement deleteStmt = dbManager.getConnection()
                            .prepareStatement(deleteSql)) {
                        deleteStmt.setInt(1, eventId);
                        int affectedRows = deleteStmt.executeUpdate();
                        return affectedRows > 0;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Search for events based on various criteria
     *
     * @param filters Map of filter names to values (sportType, skillLevel,
     *                maxPrice,
     *                locationName, startDate, endDate, etc.)
     * @return List of events matching the criteria
     */
    public List<Event> searchEvents(Map<String, Object> filters) {
        List<Event> events = new java.util.ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM events WHERE 1=1");
        java.util.List<Object> params = new java.util.ArrayList<>();
        if (filters != null) {
            if (filters.containsKey("sportType")) {
                sql.append(" AND sport_type = ?");
                params.add(filters.get("sportType"));
            }
            if (filters.containsKey("skillLevel")) {
                sql.append(" AND skill_level = ?");
                params.add(filters.get("skillLevel"));
            }
            if (filters.containsKey("maxPrice")) {
                sql.append(" AND price <= ?");
                params.add(filters.get("maxPrice"));
            }
            if (filters.containsKey("locationName")) {
                sql.append(" AND location_name LIKE ?");
                params.add("%" + filters.get("locationName") + "%");
            }
            if (filters.containsKey("startDate")) {
                sql.append(" AND event_date >= ? AND event_date < ?");
                Object startDate = filters.get("startDate");
                java.time.LocalDateTime start;
                if (startDate instanceof java.time.LocalDateTime) {
                    start = (java.time.LocalDateTime) startDate;
                } else {
                    start = java.time.LocalDateTime.parse(startDate.toString());
                }
                java.time.LocalDateTime end = start.plusDays(1);
                params.add(java.sql.Timestamp.valueOf(start));
                params.add(java.sql.Timestamp.valueOf(end));
            }
            if (filters.containsKey("endDate")) {
                sql.append(" AND event_date <= ?");
                Object endDate = filters.get("endDate");
                if (endDate instanceof java.time.LocalDateTime) {
                    params.add(java.sql.Timestamp.valueOf((java.time.LocalDateTime) endDate));
                } else {
                    params.add(endDate.toString());
                }
            }
        }
        sql.append(" ORDER BY event_date");
        try (java.sql.PreparedStatement stmt = dbManager.getConnection().prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            try (java.sql.ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Event event = new Event();
                    event.setId(rs.getInt("id"));
                    event.setTitle(rs.getString("title"));
                    event.setDescription(rs.getString("description"));
                    event.setSportType(rs.getString("sport_type"));
                    event.setSkillLevel(rs.getString("skill_level"));
                    event.setCreatorId(rs.getInt("creator_id"));
                    event.setLocationName(rs.getString("location_name"));
                    event.setLatitude(rs.getDouble("latitude"));
                    event.setLongitude(rs.getDouble("longitude"));
                    java.sql.Timestamp eventDateTs = rs.getTimestamp("event_date");
                    if (eventDateTs != null) {
                        event.setEventDate(eventDateTs.toLocalDateTime());
                    }
                    event.setPrice(rs.getDouble("price"));
                    event.setMaxParticipants(rs.getInt("max_participants"));
                    java.sql.Timestamp createdAtTs = rs.getTimestamp("created_at");
                    if (createdAtTs != null) {
                        event.setCreatedAt(createdAtTs.toLocalDateTime());
                    }

                    // Load participants for each event
                    List<User> participants = getEventParticipants(event.getId());
                    event.setParticipants(participants);

                    events.add(event);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return events;
    }

    /**
     * Search for events near a geographic location
     *
     * @param latitude  Center latitude
     * @param longitude Center longitude
     * @param radiusKm  Search radius in kilometers
     * @param limit     Maximum number of results to return
     * @return List of events within the radius
     */
    public List<Event> searchEventsByLocation(double latitude, double longitude,
            double radiusKm, int limit) {

        return null; // Placeholder return
    }

    /**
     * Get events created by a specific user
     *
     * @param userId The creator's user ID
     * @return List of events created by the user
     */
    public List<Event> getEventsByCreator(int userId) {
        List<Event> events = new java.util.ArrayList<>();
        String sql = "SELECT * FROM events WHERE creator_id = ? ORDER BY event_date";
        try (java.sql.PreparedStatement stmt = dbManager.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (java.sql.ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Event event = new Event();
                    event.setId(rs.getInt("id"));
                    event.setTitle(rs.getString("title"));
                    event.setDescription(rs.getString("description"));
                    event.setSportType(rs.getString("sport_type"));
                    event.setSkillLevel(rs.getString("skill_level"));
                    event.setCreatorId(rs.getInt("creator_id"));
                    event.setLocationName(rs.getString("location_name"));
                    event.setLatitude(rs.getDouble("latitude"));
                    event.setLongitude(rs.getDouble("longitude"));
                    java.sql.Timestamp eventDateTs = rs.getTimestamp("event_date");
                    if (eventDateTs != null) {
                        event.setEventDate(eventDateTs.toLocalDateTime());
                    }
                    event.setPrice(rs.getDouble("price"));
                    event.setMaxParticipants(rs.getInt("max_participants"));
                    java.sql.Timestamp createdAtTs = rs.getTimestamp("created_at");
                    if (createdAtTs != null) {
                        event.setCreatedAt(createdAtTs.toLocalDateTime());
                    }

                    // Load participants for each event
                    List<User> participants = getEventParticipants(event.getId());
                    event.setParticipants(participants);

                    events.add(event);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return events;
    }

    /**
     * Get events that a user is participating in
     *
     * @param userId The participant's user ID
     * @return List of events the user is participating in
     */
    public List<Event> getEventsByParticipant(int userId) {
        List<Event> events = new java.util.ArrayList<>();
        String sql = "SELECT e.* FROM events e JOIN participants p ON e.id = p.event_id WHERE p.user_id = ? ORDER BY e.event_date";
        try (java.sql.PreparedStatement stmt = dbManager.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (java.sql.ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Event event = new Event();
                    event.setId(rs.getInt("id"));
                    event.setTitle(rs.getString("title"));
                    event.setDescription(rs.getString("description"));
                    event.setSportType(rs.getString("sport_type"));
                    event.setSkillLevel(rs.getString("skill_level"));
                    event.setCreatorId(rs.getInt("creator_id"));
                    event.setLocationName(rs.getString("location_name"));
                    event.setLatitude(rs.getDouble("latitude"));
                    event.setLongitude(rs.getDouble("longitude"));
                    java.sql.Timestamp eventDateTs = rs.getTimestamp("event_date");
                    if (eventDateTs != null) {
                        event.setEventDate(eventDateTs.toLocalDateTime());
                    }
                    event.setPrice(rs.getDouble("price"));
                    event.setMaxParticipants(rs.getInt("max_participants"));
                    java.sql.Timestamp createdAtTs = rs.getTimestamp("created_at");
                    if (createdAtTs != null) {
                        event.setCreatedAt(createdAtTs.toLocalDateTime());
                    }

                    // Load participants for each event
                    List<User> participants = getEventParticipants(event.getId());
                    event.setParticipants(participants);

                    events.add(event);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return events;
    }

    public boolean joinEvent(int eventId, int userId) {
        String checkSql = "SELECT COUNT(*) FROM participants WHERE event_id = ? AND user_id = ?";
        String countSql = "SELECT COUNT(*) AS cnt FROM participants WHERE event_id = ?";
        String maxSql = "SELECT max_participants FROM events WHERE id = ?";
        String insertSql = "INSERT INTO participants (user_id, event_id) VALUES (?, ?)";
        try (
                java.sql.PreparedStatement checkStmt = dbManager.getConnection().prepareStatement(checkSql);
                java.sql.PreparedStatement countStmt = dbManager.getConnection().prepareStatement(countSql);
                java.sql.PreparedStatement maxStmt = dbManager.getConnection().prepareStatement(maxSql);
                java.sql.PreparedStatement insertStmt = dbManager.getConnection().prepareStatement(insertSql)) {
            checkStmt.setInt(1, eventId);
            checkStmt.setInt(2, userId);
            try (java.sql.ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return false; // already joined
                }
            }
            countStmt.setInt(1, eventId);
            int participantCount = 0;
            try (java.sql.ResultSet rs = countStmt.executeQuery()) {
                if (rs.next())
                    participantCount = rs.getInt("cnt");
            }
            maxStmt.setInt(1, eventId);
            int maxParticipants = 0;
            try (java.sql.ResultSet rs = maxStmt.executeQuery()) {
                if (rs.next())
                    maxParticipants = rs.getInt("max_participants");
            }
            if (maxParticipants > 0 && participantCount >= maxParticipants) {
                return false; // event full
            }
            insertStmt.setInt(1, userId);
            insertStmt.setInt(2, eventId);
            int affectedRows = insertStmt.executeUpdate();
            return affectedRows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean leaveEvent(int eventId, int userId) {
        String sql = "DELETE FROM participants WHERE event_id = ? AND user_id = ?";
        try (java.sql.PreparedStatement stmt = dbManager.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, eventId);
            stmt.setInt(2, userId);
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Add a participant to an event
     *
     * @param eventId The ID of the event
     * @param userId  The ID of the user joining the event
     * @return true if the user was successfully added as a participant
     */
    public boolean addParticipant(int eventId, int userId) {
        // First check if the user is already a participant
        String checkSql = "SELECT * FROM participants WHERE event_id = ? AND user_id = ?";
        try (java.sql.PreparedStatement checkStmt = dbManager.getConnection().prepareStatement(checkSql)) {
            checkStmt.setInt(1, eventId);
            checkStmt.setInt(2, userId);
            try (java.sql.ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    // User is already a participant
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        // Check if event has space for more participants
        Event event = getEventById(eventId);
        if (event != null && !event.hasSpace()) {
            return false;
        }

        // Add the user as a participant
        String sql = "INSERT INTO participants (event_id, user_id, joined_at) VALUES (?, ?, CURRENT_TIMESTAMP)";
        try (java.sql.PreparedStatement stmt = dbManager.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, eventId);
            stmt.setInt(2, userId);
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Remove a participant from an event
     *
     * @param eventId The ID of the event
     * @param userId  The ID of the user leaving the event
     * @return true if the user was successfully removed as a participant
     */
    public boolean removeParticipant(int eventId, int userId) {
        // Check if user is the creator (creators can't leave their own events)
        Event event = getEventById(eventId);
        if (event != null && event.getCreatorId() == userId) {
            return false;
        }

        // Remove the user from participants
        String sql = "DELETE FROM participants WHERE event_id = ? AND user_id = ?";
        try (java.sql.PreparedStatement stmt = dbManager.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, eventId);
            stmt.setInt(2, userId);
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get all participants for an event
     *
     * @param eventId The ID of the event
     * @return List of users participating in the event
     */
    public List<User> getEventParticipants(int eventId) {
        List<User> participants = new java.util.ArrayList<>();
        String sql = "SELECT u.* FROM users u JOIN participants p ON u.id = p.user_id WHERE p.event_id = ?";
        try (java.sql.PreparedStatement stmt = dbManager.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, eventId);
            try (java.sql.ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    User user = new User();
                    user.setId(rs.getInt("id"));
                    user.setUsername(rs.getString("username"));
                    user.setEmail(rs.getString("email"));
                    user.setFullName(rs.getString("full_name"));
                    participants.add(user);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return participants;
    }

    public boolean isParticipating(int eventId, int userId) {
        String sql = "SELECT 1 FROM participants WHERE event_id = ? AND user_id = ?";
        try (java.sql.PreparedStatement stmt = dbManager.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, eventId);
            stmt.setInt(2, userId);
            try (java.sql.ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Review> getEventReviews(int eventId) {
        List<Review> reviews = new java.util.ArrayList<>();
        String sql = "SELECT * FROM reviews WHERE event_id = ?";
        try (java.sql.PreparedStatement stmt = dbManager.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, eventId);
            try (java.sql.ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Review review = new Review();
                    review.setId(rs.getInt("id"));
                    review.setEventId(rs.getInt("event_id"));
                    review.setReviewerId(rs.getInt("reviewer_id"));
                    review.setRating(rs.getInt("rating"));
                    review.setComment(rs.getString("comment"));
                    java.sql.Timestamp createdAtTs = rs.getTimestamp("created_at");
                    if (createdAtTs != null) {
                        review.setCreatedAt(createdAtTs.toLocalDateTime());
                    }
                    reviews.add(review);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return reviews;
    }
}
