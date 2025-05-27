package com.example.controller;

import com.example.DatabaseManager;
import com.example.service.ChatService;
import com.example.service.EventService;
import com.example.service.FriendService;
import com.example.service.MapService;
import com.example.service.ReviewService;
import com.example.service.UserService;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * Base controller class that provides access to services for all controllers.
 */
public abstract class BaseController {
    // Database manager
    protected DatabaseManager dbManager;

    // Services
    protected UserService userService;
    protected EventService eventService;
    protected MapService mapService;
    protected ChatService chatService;
    protected ReviewService reviewService;

    // Constructors
    public BaseController() {
        this.dbManager = new DatabaseManager();
        initializeServices();
    }

    public BaseController(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        initializeServices();
    }

    /**
     * Initialize all service objects
     */
    private void initializeServices() {
        userService = new UserService(dbManager);
        eventService = new EventService(dbManager);
        mapService = new MapService();
        chatService = new ChatService(dbManager);
        reviewService = new ReviewService(dbManager);
    }

    /**
     * Get the database manager
     *
     * @return DatabaseManager instance
     */
    protected DatabaseManager getDatabaseManager() {
        return dbManager;
    }

    /**
     * Show error message to user
     */
    protected void showErrorMessage(String title, String message) {
        System.err.println(title + ": " + message);
    }

    /**
     * Load a new scene
     */
    protected void loadScene(String fxmlPath, String title) throws Exception {
        // Basic implementation - this would need to be enhanced
        System.out.println("Loading scene: " + fxmlPath + " with title: " + title);
    }

    /**
     * Method to be implemented by each controller to initialize its specific
     * components
     */
    public void initialize() {
        // Default empty implementation
    }
}
