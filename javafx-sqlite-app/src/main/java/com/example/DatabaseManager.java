package com.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages SQLite database operations
 */
public class DatabaseManager {
    
    private Connection connection;
    private final String DB_URL = "jdbc:sqlite:application.db";
    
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
     * Creates a sample table if it doesn't exist
     */
    public void createTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS users (" +
                     "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                     "name TEXT NOT NULL," +
                     "email TEXT UNIQUE," +
                     "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
                     
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        }
    }
    
    /**
     * Inserts sample data into the table
     */
    public void insertSampleData() throws SQLException {
        String sql = "INSERT INTO users (name, email) VALUES (?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            // Sample record 1
            pstmt.setString(1, "John Doe");
            pstmt.setString(2, "john@example.com");
            pstmt.executeUpdate();
            
            // Sample record 2
            pstmt.setString(1, "Jane Smith");
            pstmt.setString(2, "jane@example.com");
            pstmt.executeUpdate();
            
            // Sample record 3
            pstmt.setString(1, "Bob Johnson");
            pstmt.setString(2, "bob@example.com");
            pstmt.executeUpdate();
        }
    }
    
    /**
     * Queries and returns all data from the users table
     */
    public String queryData() throws SQLException {
        StringBuilder result = new StringBuilder();
        String sql = "SELECT * FROM users";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            result.append("ID\tNAME\t\tEMAIL\t\t\tCREATED AT\n");
            result.append("-----------------------------------------------------------------\n");
            
            // Process result set
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String email = rs.getString("email");
                String createdAt = rs.getString("created_at");
                
                result.append(id).append("\t")
                      .append(name).append("\t\t")
                      .append(email).append("\t\t")
                      .append(createdAt).append("\n");
            }
            
            if (result.toString().contains("ID")) {
                return result.toString();
            } else {
                return "No data found in the database.";
            }
        }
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
