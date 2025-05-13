package com.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Modality;

import com.jfoenix.controls.*;

import org.controlsfx.control.Notifications;

import com.example.service.MapService;
import com.example.controller.MapView;
import com.example.model.Event;
import com.example.service.EventService;
import com.example.controller.CreateEventController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

/**
 * Sports Events Organizer Application
 */
public class App extends Application {
    // Database manager
    private DatabaseManager dbManager;

    // Event service
    private EventService eventService;
    
    // UI components
    private BorderPane mainLayout;
    private WebView mapView;
    private ListView<String> eventsList;
    private StackPane contentArea;

    // Authentication state
    private boolean isLoggedIn = false;
    private int currentUserId = -1;
    private String currentUsername = "";

    // Field to store the list of events - added at the class level
    private List<Event> eventsData = new ArrayList<>();

    @Override
    public void start(Stage stage) {
        // Initialize database manager
        dbManager = new DatabaseManager();
        eventService = new EventService();
        try {
            dbManager.createTables();
        } catch (Exception e) {
            showError("Database initialization error", e.getMessage());
        }

        // If not logged in, show login screen first
        if (!isLoggedIn) {
            showLoginScreen(stage);
            return;
        }

        // Main application layout
        mainLayout = new BorderPane();

        // Create components
        createTopNavigation();
        createMapView();
        createRightSidebar();

        // Scene setup
        Scene scene = new Scene(mainLayout, 1200, 800);
        stage.setTitle("Sports Events Organizer");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Create the login and registration screen
     */
    private void showLoginScreen(Stage stage) {
        // TODO: Implement login and registration UI
        // This area will be implemented by Mateusz (Authentication module)

        // Temporary login simulation for building the application
        isLoggedIn = true;
        currentUserId = 1;
        currentUsername = "testuser";

        // After successful login, show main application
        start(stage);
    }

    /**
     * Create the top navigation bar
     */
    private void createTopNavigation() {
        HBox topNav = new HBox(20);
        topNav.setPadding(new Insets(10, 15, 10, 15));
        topNav.setStyle("-fx-background-color: #2196F3;");
        topNav.setAlignment(Pos.CENTER_LEFT);

        // Events section
        Button createEventBtn = new JFXButton("Create Event");
        Button myEventsBtn = new JFXButton("My Events");
        Button calendarBtn = new JFXButton("Calendar");

        // Friends section
        MenuButton friendsMenu = new MenuButton("Friends");
        MenuItem inviteFriendItem = new MenuItem("Invite Friend");
        MenuItem friendsListItem = new MenuItem("Friends List");
        friendsMenu.getItems().addAll(inviteFriendItem, friendsListItem);

        // Settings (user menu)
        MenuButton userMenu = new MenuButton(currentUsername);
        MenuItem profileItem = new MenuItem("Edit Profile");
        MenuItem notificationsItem = new MenuItem("Notifications");
        MenuItem chatItem = new MenuItem("Chat");
        MenuItem invitationsItem = new MenuItem("Invitations");
        MenuItem logoutItem = new MenuItem("Logout");
        userMenu.getItems().addAll(profileItem, notificationsItem, chatItem, invitationsItem, new SeparatorMenuItem(),
                logoutItem);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topNav.getChildren().addAll(createEventBtn, myEventsBtn, calendarBtn, spacer, friendsMenu, userMenu);

        
        // Connect Create Event button to showCreateEventForm
        createEventBtn.setOnAction(e -> showCreateEventForm());
        
        // TODO: Implement event handlers for all navigation buttons

        mainLayout.setTop(topNav);
    }

    /**
     * Create the central map view area
     */
    private void createMapView() {
        contentArea = new StackPane();
        contentArea.setPadding(new Insets(10));

        MapService mapService = new MapService();
        
        // Create the map view component
        MapView mapView = new MapView(mapService);

        // Map filters
        HBox filterBar = createFilterBar();

        VBox mapContainer = new VBox(10);
        mapContainer.getChildren().addAll(filterBar, mapView);
        VBox.setVgrow(mapView, Priority.ALWAYS);

        contentArea.getChildren().add(mapContainer);
        mainLayout.setCenter(contentArea);
    }

    /**
     * Create filter bar for the map
     */
    private HBox createFilterBar() {
        HBox filterBar = new HBox(10);
        filterBar.setPadding(new Insets(5));
        filterBar.setStyle("-fx-background-color: #f5f5f5; -fx-border-color: #ddd; -fx-border-width: 0 0 1 0;");

        // Sport discipline filter
        ComboBox<String> sportFilter = new ComboBox<>();
        sportFilter.setPromptText("Sport Type");
        sportFilter.getItems().addAll("Football", "Basketball", "Tennis", "Running", "Cycling", "Swimming");

        // Skill level filter
        ComboBox<String> skillFilter = new ComboBox<>();
        skillFilter.setPromptText("Skill Level");
        skillFilter.getItems().addAll("Beginner", "Intermediate", "Advanced", "Professional");

        // Price range filter
        Slider priceSlider = new Slider(0, 100, 50);
        priceSlider.setPrefWidth(150);
        Label priceLabel = new Label("Max Price: $50");
        priceSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            priceLabel.setText(String.format("Max Price: $%.0f", newVal));
        });

        // Date filter
        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("Event Date");

        // Apply filters button
        Button applyFiltersBtn = new JFXButton("Apply Filters");
        applyFiltersBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");

        // TODO: Implement filter functionality
        // This area will be implemented by Michał (Search and filter module)

        // Connect filter button to event search
        applyFiltersBtn.setOnAction(e -> {
            Map<String, Object> filters = new HashMap<>();
            if (sportFilter.getValue() != null) filters.put("sportType", sportFilter.getValue());
            if (skillFilter.getValue() != null) filters.put("skillLevel", skillFilter.getValue());
            filters.put("maxPrice", priceSlider.getValue());
            if (datePicker.getValue() != null) filters.put("startDate", datePicker.getValue().atStartOfDay());
            // For demo, endDate is not set
            updateEventsList(filters);
        });
        
        filterBar.getChildren().addAll(new Label("Filters:"), sportFilter, skillFilter, 
                                      priceSlider, priceLabel, datePicker, applyFiltersBtn);
        
        return filterBar;
    }

    /**
     * Create the right sidebar with events list
     */
    private void createRightSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(10));
        sidebar.setPrefWidth(300);
        sidebar.setStyle("-fx-background-color: #f8f8f8; -fx-border-color: #ddd; -fx-border-width: 0 0 0 1;");

        Label sidebarTitle = new Label("Events Near You");
        sidebarTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // Events list
        eventsList = new ListView<>();
        VBox.setVgrow(eventsList, Priority.ALWAYS);
        
        // Add click handling - move the map to the location of the selected event
        eventsList.setOnMouseClicked(event -> {
            int selectedIndex = eventsList.getSelectionModel().getSelectedIndex();
            if (selectedIndex >= 0 && selectedIndex < eventsData.size()) {
                Event selectedEvent = eventsData.get(selectedIndex);
                if (selectedEvent != null) {
                    double lat = selectedEvent.getLatitude();
                    double lng = selectedEvent.getLongitude();
                    System.out.println("Moving map to location: " + selectedEvent.getLocationName() + 
                                      " [" + lat + ", " + lng + "]");
                    
                    // Move the map to the event location
                    showEventOnMap(selectedEvent);
                }
            }
        });

        // Load events from database
        updateEventsList(new HashMap<>());

        sidebar.getChildren().addAll(sidebarTitle, eventsList);
        mainLayout.setRight(sidebar);
    }

    /**
     * Update the events list in the sidebar using EventService
     */
    private void updateEventsList(Map<String, Object> filters) {
        eventsList.getItems().clear();
        eventsData.clear();  // Clear the previous list of events
        
        List<Event> events = eventService.searchEvents(filters);
        if (events == null || events.isEmpty()) {
            eventsList.getItems().add("No events found.");
        } else {
            for (Event event : events) {
                // Add event to data list
                eventsData.add(event);
                
                // Add event information to the UI list
                String display = String.format("%s - %s - %s", 
                                             event.getSportType(), 
                                             event.getLocationName(), 
                                             event.getEventDate());
                eventsList.getItems().add(display);
            }
        }
    }
    
    /**
     * Show an event creation form
     */
    private void showCreateEventForm() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/view/CreateEventForm.fxml"));
            Parent root = loader.load();

            CreateEventController controller = loader.getController();
            controller.setCurrentUserId(currentUserId);
            controller.setCallback(new CreateEventController.EventCreationCallback() {
                @Override
                public void onEventCreated(Event event) {
                    // Close the window and refresh the event list
                    Stage stage = (Stage) root.getScene().getWindow();
                    stage.close();
                    updateEventsList(new HashMap<>());
                }
                @Override
                public void onCancel() {
                    Stage stage = (Stage) root.getScene().getWindow();
                    stage.close();
                }
            });

            Stage dialog = new Stage();
            dialog.setTitle("Create Event");
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(mainLayout.getScene().getWindow());
            dialog.setScene(new Scene(root));
            dialog.showAndWait();
        } catch (Exception e) {
            showError("Error", "Could not open event creation form: " + e.getMessage());
        }
    }

    /**
     * Display user's events
     */
    private void showMyEvents() {
        // TODO: Implement UI for displaying user's events
        // This will be part of Michał's module
    }

    /**
     * Show the calendar view of events
     */
    private void showCalendar() {
        // TODO: Implement calendar view
        // This will be part of Dominik's module for calendar integration
    }

    /**
     * Display the map with event locations
     */
    private void showMap() {
        // TODO: Implement interactive map with event pins
        // This will be part of Dominik's module for map integration
    }

    /**
     * Show friend invitations interface
     */
    private void showFriendInvite() {
        // TODO: Implement friend invitation UI
        // This will be part of Łukasz's module for friend management
    }

    /**
     * Show friends list
     */
    private void showFriendsList() {
        // TODO: Implement friends list UI
        // This will be part of Łukasz's module for friend management
    }

    /**
     * Show chat interface
     */
    private void showChat() {
        // TODO: Implement chat UI
        // This will be part of Łukasz's module for chat
    }

    /**
     * Show notifications panel
     */
    private void showNotifications() {
        // TODO: Implement notifications UI
        // This will be part of Mateusz's module for notifications
    }

    /**
     * Display user profile editing form
     */
    private void showProfileEditor() {
        // TODO: Implement profile editing UI
        // This will be part of Mateusz's module for user profile management
    }

    /**
     * Shows the selected event on the map, centering the view on its location
     */
    private void showEventOnMap(Event event) {
        if (event == null) return;
        
        // Find MapView in component hierarchy
        for (javafx.scene.Node node : contentArea.getChildren()) {
            if (node instanceof VBox) {
                VBox mapContainer = (VBox) node;
                for (javafx.scene.Node child : mapContainer.getChildren()) {
                    if (child instanceof MapView) {
                        MapView mapViewComponent = (MapView) child;
                        
                        // Get event data
                        double lat = event.getLatitude();
                        double lng = event.getLongitude();
                        double zoom = 15.0; // Appropriate zoom level to see the area
                        String locationName = event.getLocationName();
                        
                        System.out.println("Moving to event location: " + locationName);
                        System.out.println("Coordinates: " + lat + ", " + lng);
                        
                        // Prepare MapService with appropriate parameters
                        MapService mapService = new MapService();
                        
                        // Display event location on the map
                        mapViewComponent.setMapLocation(mapService, lat, lng, zoom, locationName);
                        
                        break;
                    }
                }
            }
        }
    }

    /**
     * Helper method to show error dialogs
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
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
