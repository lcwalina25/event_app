package com.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * JavaFX App with SQLite Database Integration
 */
public class App extends Application 
{
    private DatabaseManager dbManager;
    private TextArea resultArea;
    
    @Override
    public void start(Stage stage) {
        // Initialize database manager
        dbManager = new DatabaseManager();
        
        // Create UI components
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));
        
        // Title
        Label titleLabel = new Label("JavaFX SQLite Application");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        // Buttons
        Button createTableBtn = new Button("Create Table");
        Button queryDataBtn = new Button("Query Data");
        Button insertDataBtn = new Button("Insert Test Data");
        
        HBox buttonBox = new HBox(10, createTableBtn, queryDataBtn, insertDataBtn);
        
        // Result area
        resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setPrefHeight(300);
        
        // Layout
        VBox topBox = new VBox(10, titleLabel, buttonBox);
        root.setTop(topBox);
        root.setCenter(resultArea);
        
        // Button actions
        createTableBtn.setOnAction(e -> createTable());
        queryDataBtn.setOnAction(e -> queryData());
        insertDataBtn.setOnAction(e -> insertData());
        
        // Scene setup
        Scene scene = new Scene(root, 600, 400);
        stage.setTitle("JavaFX SQLite App");
        stage.setScene(scene);
        stage.show();
    }
    
    private void createTable() {
        try {
            dbManager.createTable();
            resultArea.setText("Table created successfully!");
        } catch (Exception e) {
            resultArea.setText("Error creating table: " + e.getMessage());
        }
    }
    
    private void queryData() {
        try {
            String result = dbManager.queryData();
            resultArea.setText(result);
        } catch (Exception e) {
            resultArea.setText("Error querying data: " + e.getMessage());
        }
    }
    
    private void insertData() {
        try {
            dbManager.insertSampleData();
            resultArea.setText("Sample data inserted successfully!");
        } catch (Exception e) {
            resultArea.setText("Error inserting data: " + e.getMessage());
        }
    }
    
    @Override
    public void stop() {
        // Close database connection when app closes
        if (dbManager != null) {
            dbManager.closeConnection();
        }
    }
    
    public static void main(String[] args) {
        launch();
    }
}
