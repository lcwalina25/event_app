package com.example.controller;

import com.example.DatabaseManager;
import com.example.service.ChatService;
import com.example.service.EventService;
import com.example.service.MapService;
import com.example.service.ReviewService;
import com.example.service.UserService;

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
        userService = new UserService();
        eventService = new EventService(dbManager);
        mapService = new MapService();
        chatService = new ChatService(dbManager);
        reviewService = new ReviewService();
    }

    /**
     * Method to be implemented by each controller to initialize its specific
     * components
     */
    public abstract void initialize();
}
