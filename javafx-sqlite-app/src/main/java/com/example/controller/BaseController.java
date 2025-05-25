package com.example.controller;

import com.example.service.*;
import com.example.DatabaseManager;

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

    // Constructor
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
        chatService = new ChatService();
        reviewService = new ReviewService();
    }

    /**
     * Method to be implemented by each controller to initialize its specific components
     */
    public abstract void initialize();
}
