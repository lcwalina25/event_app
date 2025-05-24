package com.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages database operations for sports events application
 */
public class DatabaseManager {

    private Connection connection;
    private final String DB_URL = "jdbc:sqlite:" + System.getProperty("user.dir") + "/application.db";

    /**
     * Constructor - establishes database connection
     */
    public DatabaseManager() {
        try {
            // Create connection to SQLite database
            connection = DriverManager.getConnection(DB_URL);
            System.out.println("Database connection established");
        } catch (SQLException e) {
            System.err.println("Error connecting to database: " + e.getMessage());
        }
    }

    /**
     * Creates database tables if they don't exist
     */
    public void createTables() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            // Users table
            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "username TEXT NOT NULL UNIQUE," +
                    "password TEXT NOT NULL," +
                    "email TEXT UNIQUE," +
                    "full_name TEXT," +
                    "profile_picture TEXT," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            // Events table
            stmt.execute("CREATE TABLE IF NOT EXISTS events (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "title TEXT NOT NULL," +
                    "description TEXT," +
                    "sport_type TEXT NOT NULL," +
                    "skill_level TEXT," +
                    "creator_id INTEGER NOT NULL," +
                    "location_name TEXT," +
                    "latitude REAL," +
                    "longitude REAL," +
                    "event_date TIMESTAMP," +
                    "price REAL," +
                    "max_participants INTEGER," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY(creator_id) REFERENCES users(id))");

            // Participants table (many-to-many relationship)
            stmt.execute("CREATE TABLE IF NOT EXISTS participants (" +
                    "user_id INTEGER," +
                    "event_id INTEGER," +
                    "joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "PRIMARY KEY(user_id, event_id)," +
                    "FOREIGN KEY(user_id) REFERENCES users(id)," +
                    "FOREIGN KEY(event_id) REFERENCES events(id))");

            // Friends table (many-to-many relationship)
            stmt.execute("CREATE TABLE IF NOT EXISTS friends (" +
                    "user_id INTEGER," +
                    "friend_id INTEGER," +
                    "status TEXT," + // pending, accepted, rejected
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "PRIMARY KEY(user_id, friend_id)," +
                    "FOREIGN KEY(user_id) REFERENCES users(id)," +
                    "FOREIGN KEY(friend_id) REFERENCES users(id))");

            // Messages table
            stmt.execute("CREATE TABLE IF NOT EXISTS messages (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "sender_id INTEGER NOT NULL," +
                    "receiver_id INTEGER," + // null for group messages
                    "event_id INTEGER," + // null for direct messages
                    "content TEXT NOT NULL," +
                    "sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "read_at TIMESTAMP," +
                    "FOREIGN KEY(sender_id) REFERENCES users(id)," +
                    "FOREIGN KEY(receiver_id) REFERENCES users(id)," +
                    "FOREIGN KEY(event_id) REFERENCES events(id))");

            // Notifications table
            stmt.execute("CREATE TABLE IF NOT EXISTS notifications (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "user_id INTEGER NOT NULL," +
                    "type TEXT NOT NULL," + // event_invite, friend_request, event_reminder, etc.
                    "content TEXT NOT NULL," +
                    "related_id INTEGER," + // can be event_id, user_id depending on type
                    "is_read BOOLEAN DEFAULT 0," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY(user_id) REFERENCES users(id))");

            // Reviews table
            stmt.execute("CREATE TABLE IF NOT EXISTS reviews (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "event_id INTEGER NOT NULL," +
                    "reviewer_id INTEGER NOT NULL," +
                    "rating INTEGER NOT NULL," + // 1-5 stars
                    "comment TEXT," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY(event_id) REFERENCES events(id)," +
                    "FOREIGN KEY(reviewer_id) REFERENCES users(id))");
        }
    }

    /**
     * Inserts sample data into the tables
     */
    public void insertSampleData() throws SQLException {
        // TODO: Implement sample data insertion for the sports events app
        // This will be implemented later to add test users, events, etc.
    }

    /**
     * Queries and returns all events
     */
    public String queryEvents() throws SQLException {
        StringBuilder result = new StringBuilder();
        String sql = "SELECT e.*, u.username FROM events e JOIN users u ON e.creator_id = u.id ORDER BY event_date";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            result.append("ID\tTITLE\t\tSPORT\t\tLOCATION\t\tDATE\t\tCREATOR\n");
            result.append("-----------------------------------------------------------------\n");

            // Process result set
            while (rs.next()) {
                int id = rs.getInt("id");
                String title = rs.getString("title");
                String sport = rs.getString("sport_type");
                String location = rs.getString("location_name");
                String eventDate = rs.getString("event_date");
                String creator = rs.getString("username");

                result.append(id).append("\t")
                        .append(title).append("\t\t")
                        .append(sport).append("\t\t")
                        .append(location).append("\t\t")
                        .append(eventDate).append("\t\t")
                        .append(creator).append("\n");
            }

            if (result.toString().contains("ID")) {
                return result.toString();
            } else {
                return "No events found in the database.";
            }
        }
    }

    /**
     * Find events by location, sport type and other filters
     *
     * @param sportType  The type of sport (optional)
     * @param skillLevel The skill level (optional)
     * @param maxPrice   Maximum price (optional)
     * @param latitude   Center latitude for location search (optional)
     * @param longitude  Center longitude for location search (optional)
     * @param radius     Search radius in km (optional)
     * @return List of matching events
     */
    public List<String> findEvents(String sportType, String skillLevel, Double maxPrice,
            Double latitude, Double longitude, Double radius) throws SQLException {
        // Build dynamic query based on provided filters
        // This is a placeholder - actual implementation would use the filters to query
        // the database

        List<String> events = new ArrayList<>();

        // TODO: Implement actual filtering logic
        // This is where the map integration and search filters would be implemented

        return events;
    }

    /**
     * Returns the JDBC connection
     */
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL);
                System.out.println("Database connection re-established");
            }
        } catch (SQLException e) {
            System.err.println("Error re-establishing database connection: " + e.getMessage());
        }
        return connection;
    }

    /**
     * Closes the database connection
     */
    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Database connection closed");
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            }
        }
    }
}
