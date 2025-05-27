package com.example.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.example.DatabaseManager;
import com.example.model.Event;
import com.example.model.Message;
import com.example.model.User;

/**
 * Service for chat and messaging functionality. This class is part of Łukasz's
 * module for chat functionality.
 */
public class ChatService {

    private DatabaseManager db;

    public ChatService(DatabaseManager db) {
        this.db = db;
    }

    /**
     * Helper method to parse datetime from database - NEVER returns current time for old messages
     */
    private LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null) {
            return null;
        }
        try {
            // Try parsing as LocalDateTime string first
            return LocalDateTime.parse(dateTimeStr);
        } catch (Exception e1) {
            try {
                // Try parsing as SQL timestamp format
                return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            } catch (Exception e2) {
                try {
                    // Try parsing with milliseconds
                    return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
                } catch (Exception e3) {
                    try {
                        // Try parsing with T separator
                        return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
                    } catch (Exception e4) {
                        try {
                            // Try parsing with T separator and milliseconds
                            return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS"));
                        } catch (Exception e5) {
                            // If all parsing fails, use a very old date to preserve message order
                            // This ensures old messages don't jump to current time
                            System.err.println("Could not parse datetime: " + dateTimeStr + " - using fallback date");
                            return LocalDateTime.of(2020, 1, 1, 0, 0, 0);
                        }
                    }
                }
            }
        }
    }

    /**
     * Send a direct message to another user
     *
     * @param senderId   ID of the sender
     * @param receiverId ID of the receiver
     * @param content    Text content of the message
     * @return The created Message if successful, null otherwise
     */
    public Message sendDirectMessage(int senderId, int receiverId, String content) {
        if (content == null || content.trim().isEmpty()) {
            System.err.println("Cannot send empty message.");
            return null;
        }

        try {
            String sql = "INSERT INTO messages (sender_id, receiver_id, content, sent_at) "
                    + "VALUES (?, ?, ?, ?)";
            try (var conn = db.getConnection();
                    var stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, senderId);
                stmt.setInt(2, receiverId);
                stmt.setString(3, content);
                stmt.setTimestamp(4, java.sql.Timestamp.valueOf(LocalDateTime.now()));

                int affected = stmt.executeUpdate();
                if (affected == 0) {
                    return null;
                }

                try (var keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        int id = keys.getInt(1);
                        Message msg = new Message(senderId, receiverId, content);
                        msg.setId(id);
                        msg.setSentAt(LocalDateTime.now()); // Set current time for new messages
                        return msg;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error sending direct message: " + e.getMessage());
        }

        return null;
    }

    /**
     * Send a message to an event group chat
     *
     * @param senderId ID of the sender
     * @param eventId  ID of the event
     * @param content  Text content of the message
     * @return The created Message if successful, null otherwise
     */
    public Message sendEventMessage(int senderId, int eventId, String content) {
        if (content == null || content.trim().isEmpty()) {
            System.err.println("Cannot send empty group message.");
            return null;
        }

        try {
            String sql = "INSERT INTO messages (sender_id, event_id, content, sent_at) VALUES (?, ?, ?, ?)";
            Connection conn = db.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, senderId);
            stmt.setInt(2, eventId);
            stmt.setString(3, content);
            stmt.setTimestamp(4, java.sql.Timestamp.valueOf(LocalDateTime.now()));

            int affected = stmt.executeUpdate();
            if (affected == 0) {
                return null;
            }

            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                int id = keys.getInt(1);
                Message msg = new Message(senderId, null, eventId, content);
                msg.setId(id);
                msg.setSentAt(LocalDateTime.now()); // Set current time for new messages
                return msg;
            }

            keys.close();
            stmt.close();
            conn.close();

        } catch (Exception e) {
            System.err.println("Error sending group message: " + e.getMessage());
        }

        return null;
    }

    /**
     * Get chat messages between two users
     *
     * @param userId1 ID of first user
     * @param userId2 ID of second user
     * @param limit   Maximum number of messages to retrieve
     * @param offset  Offset for pagination
     * @return List of messages between the users, sorted by sentAt in
     *         descending order
     */
    public List<Message> getDirectMessages(int userId1, int userId2, int limit, int offset) {
        List<Message> messages = new ArrayList<>();

        String sql = "SELECT * FROM messages " +
                "WHERE ((sender_id = ? AND receiver_id = ?) " +
                "OR (sender_id = ? AND receiver_id = ?)) " +
                "AND event_id IS NULL " +
                "ORDER BY sent_at DESC " +
                "LIMIT ? OFFSET ?";

        try (
                Connection conn = db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId1);
            stmt.setInt(2, userId2);
            stmt.setInt(3, userId2);
            stmt.setInt(4, userId1);
            stmt.setInt(5, limit);
            stmt.setInt(6, offset);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Message msg = new Message(
                        rs.getInt("sender_id"),
                        rs.getInt("receiver_id"),
                        rs.getString("content"));
                msg.setId(rs.getInt("id"));

                // Handle different timestamp formats - NEVER use current time for existing messages
                try {
                    if (rs.getTimestamp("sent_at") != null) {
                        msg.setSentAt(rs.getTimestamp("sent_at").toLocalDateTime());
                    } else {
                        // Try parsing as string - but don't use current time if it fails
                        String sentAtStr = rs.getString("sent_at");
                        LocalDateTime parsedTime = parseDateTime(sentAtStr);
                        if (parsedTime != null) {
                            msg.setSentAt(parsedTime);
                        } else {
                            // Use a very old date to preserve order
                            msg.setSentAt(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
                            System.err.println("Warning: Could not parse timestamp for message ID " + rs.getInt("id"));
                        }
                    }
                } catch (Exception e) {
                    // Use a very old date to preserve order, never current time
                    System.err.println("Error parsing sent_at timestamp for message ID " + rs.getInt("id") + ": " + e.getMessage());
                    msg.setSentAt(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
                }

                try {
                    if (rs.getTimestamp("read_at") != null) {
                        msg.setReadAt(rs.getTimestamp("read_at").toLocalDateTime());
                    }
                } catch (Exception e) {
                    // read_at is optional, so ignore parsing errors
                }

                messages.add(msg);
            }

            rs.close();
        } catch (Exception e) {
            System.err.println("Error fetching direct messages: " + e.getMessage());
        }

        return messages;
    }

    /**
     * Get messages for an event's group chat
     *
     * @param eventId ID of the event
     * @param limit   Maximum number of messages to retrieve
     * @param offset  Offset for pagination
     * @return List of messages for the event, sorted by sentAt in descending
     *         order
     */
    public List<Message> getEventMessages(int eventId, int limit, int offset) {
        List<Message> messages = new ArrayList<>();

        String sql = "SELECT * FROM messages " +
                "WHERE event_id = ? " +
                "ORDER BY sent_at DESC " +
                "LIMIT ? OFFSET ?";

        try (
                Connection conn = db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, eventId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Message msg = new Message(
                        rs.getInt("sender_id"),
                        null, // brak receiver_id — to wiadomość grupowa
                        rs.getInt("event_id"),
                        rs.getString("content"));
                msg.setId(rs.getInt("id"));

                // Handle different timestamp formats - NEVER use current time for existing messages
                try {
                    if (rs.getTimestamp("sent_at") != null) {
                        msg.setSentAt(rs.getTimestamp("sent_at").toLocalDateTime());
                    } else {
                        String sentAtStr = rs.getString("sent_at");
                        LocalDateTime parsedTime = parseDateTime(sentAtStr);
                        if (parsedTime != null) {
                            msg.setSentAt(parsedTime);
                        } else {
                            msg.setSentAt(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
                            System.err.println("Warning: Could not parse timestamp for message ID " + rs.getInt("id"));
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Error parsing sent_at timestamp for message ID " + rs.getInt("id") + ": " + e.getMessage());
                    msg.setSentAt(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
                }

                try {
                    if (rs.getTimestamp("read_at") != null) {
                        msg.setReadAt(rs.getTimestamp("read_at").toLocalDateTime());
                    }
                } catch (Exception e) {
                    // read_at is optional, so ignore parsing errors
                }

                messages.add(msg);
            }

            rs.close();
        } catch (Exception e) {
            System.err.println("Error fetching event messages: " + e.getMessage());
        }

        return messages;
    }

    /**
     * Mark messages as read
     *
     * @param messageIds IDs of messages to mark as read
     * @param userId     ID of the user reading the messages
     * @return Number of messages successfully marked as read
     */
    public int markMessagesAsRead(List<Integer> messageIds, int userId) {
        if (messageIds == null || messageIds.isEmpty()) {
            return 0;
        }

        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < messageIds.size(); i++) {
            placeholders.append("?");
            if (i < messageIds.size() - 1) {
                placeholders.append(",");
            }
        }

        String sql = "UPDATE messages SET read_at = ? "
                + "WHERE id IN (" + placeholders + ") "
                + "AND read_at IS NULL "
                + "AND (receiver_id = ? OR event_id IS NOT NULL)";

        try (
                Connection conn = db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setTimestamp(1, java.sql.Timestamp.valueOf(LocalDateTime.now()));
            int i = 2;
            for (Integer id : messageIds) {
                stmt.setInt(i++, id);
            }
            stmt.setInt(i, userId);

            return stmt.executeUpdate(); // liczba zaktualizowanych rekordów
        } catch (Exception e) {
            System.err.println("Error marking messages as read: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Get count of unread messages for a user
     *
     * @param userId ID of the user
     * @return Count of unread messages
     */
    public int getUnreadMessageCount(int userId) {
        String sql = "SELECT COUNT(*) FROM messages WHERE receiver_id = ? AND read_at IS NULL";

        try (
                Connection conn = db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            rs.close();
        } catch (Exception e) {
            System.err.println("Error getting unread message count: " + e.getMessage());
        }

        return 0;
    }

    /**
     * Get recent chat conversations for a user
     *
     * @param userId ID of the user
     * @return List of users with whom the user has recent conversations
     */
    public List<User> getRecentConversations(int userId) {
        List<User> recentUsers = new ArrayList<>();

        String sql = "SELECT u.* FROM users u " +
                "JOIN ( " +
                "    SELECT " +
                "        CASE " +
                "            WHEN sender_id = ? THEN receiver_id " +
                "            WHEN receiver_id = ? THEN sender_id " +
                "        END AS partner_id, " +
                "        MAX(sent_at) as last_message " +
                "    FROM messages " +
                "    WHERE (receiver_id = ? OR sender_id = ?) " +
                "      AND event_id IS NULL " +
                "    GROUP BY partner_id " +
                "    ORDER BY last_message DESC " +
                ") sub ON u.id = sub.partner_id";

        try (
                Connection conn = db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            stmt.setInt(3, userId);
            stmt.setInt(4, userId);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setFullName(rs.getString("full_name"));
                user.setEmail(rs.getString("email"));
                user.setProfilePicture(rs.getString("profile_picture"));

                try {
                    if (rs.getTimestamp("created_at") != null) {
                        user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    }
                } catch (Exception e) {
                    // Handle timestamp parsing error - use a reasonable default
                    user.setCreatedAt(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
                }

                recentUsers.add(user);
            }

            rs.close();
        } catch (Exception e) {
            System.err.println("Error retrieving recent conversations: " + e.getMessage());
        }

        return recentUsers;
    }

    /**
     * Delete a message (only allowed for sender)
     *
     * @param messageId ID of the message to delete
     * @param userId    ID of the user attempting to delete
     * @return true if deletion was successful, false otherwise
     */
    public boolean deleteMessage(int messageId, int userId) {
        String sql = "DELETE FROM messages WHERE id = ? AND sender_id = ?";

        try (
                Connection conn = db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, messageId);
            stmt.setInt(2, userId);

            int affected = stmt.executeUpdate();
            return affected > 0;

        } catch (Exception e) {
            System.err.println("Error deleting message: " + e.getMessage());
            return false;
        }
    }

    /**
     * Search for messages containing specific text
     *
     * @param userId     ID of the user performing the search
     * @param searchText Text to search for
     * @param limit      Maximum number of results
     * @return List of messages containing the search text
     */
    public List<Message> searchMessages(int userId, String searchText, int limit) {
        List<Message> results = new ArrayList<>();

        String sql = "SELECT * FROM messages " +
                "WHERE content LIKE ? " +
                "  AND (sender_id = ? OR receiver_id = ?) " +
                "ORDER BY sent_at DESC " +
                "LIMIT ?";

        try (
                Connection conn = db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + searchText + "%");
            stmt.setInt(2, userId);
            stmt.setInt(3, userId);
            stmt.setInt(4, limit);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Message msg = new Message(
                        rs.getInt("sender_id"),
                        rs.getObject("receiver_id") != null ? rs.getInt("receiver_id") : null,
                        rs.getObject("event_id") != null ? rs.getInt("event_id") : null,
                        rs.getString("content"));
                msg.setId(rs.getInt("id"));

                try {
                    if (rs.getTimestamp("sent_at") != null) {
                        msg.setSentAt(rs.getTimestamp("sent_at").toLocalDateTime());
                    } else {
                        String sentAtStr = rs.getString("sent_at");
                        LocalDateTime parsedTime = parseDateTime(sentAtStr);
                        if (parsedTime != null) {
                            msg.setSentAt(parsedTime);
                        } else {
                            msg.setSentAt(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
                        }
                    }
                } catch (Exception e) {
                    msg.setSentAt(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
                }

                try {
                    if (rs.getTimestamp("read_at") != null) {
                        msg.setReadAt(rs.getTimestamp("read_at").toLocalDateTime());
                    }
                } catch (Exception e) {
                    // read_at is optional
                }

                results.add(msg);
            }

            rs.close();
        } catch (Exception e) {
            System.err.println("Error searching messages: " + e.getMessage());
        }

        return results;
    }

    /**
     * Get events with unread messages for a user
     *
     * @param userId ID of the user
     * @return List of events with unread messages
     */
    public List<Event> getEventsWithUnreadMessages(int userId) {
        List<Event> events = new ArrayList<>();

        String sql = "SELECT DISTINCT e.* FROM events e " +
                "JOIN messages m ON e.id = m.event_id " +
                "JOIN participants p ON p.event_id = e.id " +
                "WHERE m.read_at IS NULL " +
                "  AND p.user_id = ? " +
                "  AND m.sender_id != ? " +
                "ORDER BY m.sent_at DESC";

        try (
                Connection conn = db.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Event e = new Event();
                e.setId(rs.getInt("id"));
                e.setTitle(rs.getString("title"));
                e.setDescription(rs.getString("description"));
                e.setSportType(rs.getString("sport_type"));
                e.setSkillLevel(rs.getString("skill_level"));
                e.setCreatorId(rs.getInt("creator_id"));
                e.setLocationName(rs.getString("location_name"));
                e.setLatitude(rs.getDouble("latitude"));
                e.setLongitude(rs.getDouble("longitude"));

                try {
                    if (rs.getTimestamp("event_date") != null) {
                        e.setEventDate(rs.getTimestamp("event_date").toLocalDateTime());
                    }
                    if (rs.getTimestamp("created_at") != null) {
                        e.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    }
                } catch (Exception ex) {
                    // Handle timestamp parsing errors - use reasonable defaults
                    e.setEventDate(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
                    e.setCreatedAt(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
                }

                e.setPrice(rs.getDouble("price"));
                e.setMaxParticipants(rs.getInt("max_participants"));

                events.add(e);
            }

            rs.close();
        } catch (Exception e) {
            System.err.println("Error getting events with unread messages: " + e.getMessage());
        }

        return events;
    }

    /**
     * Establish WebSocket connection for real-time messaging
     *
     * @param userId ID of the user
     * @return Connection success status
     */
    public boolean connectWebSocket(int userId) {
        // TODO: Implement WebSocket connection for real-time messaging
        // This could be implemented by Łukasz using Tyrus WebSocket client

        return false; // Placeholder return
    }

    /**
     * Close WebSocket connection
     *
     * @param userId ID of the user
     */
    public void disconnectWebSocket(int userId) {
        // TODO: Implement WebSocket disconnection
        // This could be implemented by Łukasz
    }
}
