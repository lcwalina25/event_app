package com.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;

import com.jfoenix.controls.*;

import org.controlsfx.control.Notifications;

import com.example.controller.LoginController;
import com.example.controller.RegisterController;

/**
 * Sports Events Organizer Application
 */
public class App extends Application
{
    // Database manager
    private DatabaseManager dbManager;

    // UI components
    private BorderPane mainLayout;
    private WebView mapView;
    private ListView<String> eventsList;
    private StackPane contentArea;

    // Authentication state
    private boolean isLoggedIn = false;
    private int currentUserId = -1;
    private String currentUsername = "";

    @Override
    public void start(Stage stage) {
        dbManager = new DatabaseManager();
        try {
            dbManager.createTables();
        } catch (Exception e) {
            showError("Database initialization error", e.getMessage());
        }
        // Always show login screen first
        showLoginScreen(stage);
    }

    /**
     * Show the login screen (with registration navigation)
     */
    private void showLoginScreen(Stage stage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/resources/login.fxml"));
            LoginController controller = new LoginController(
                dbManager,
                new LoginController.AuthenticationCallback() {
                    @Override
                    public void onLoginSuccess(com.example.model.User user) {
                        isLoggedIn = true;
                        currentUserId = user.getId();
                        currentUsername = user.getUsername();
                        // Start main app
                        showMainApp(stage);
                    }
                    @Override
                    public void onLoginFailure(String errorMessage) {
                        // Optionally handle login failure
                    }
                },
                () -> showRegisterScreen(stage)
            );
            loader.setController(controller);
            Parent root = loader.load();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Logowanie");
            stage.show();
        } catch (Exception e) {
            showError("Błąd logowania", e.getMessage());
        }
    }

    /**
     * Show the registration screen
     */
    private void showRegisterScreen(Stage stage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/resources/register.fxml"));
            RegisterController controller = new RegisterController(
                dbManager,
                new RegisterController.RegistrationCallback() {
                    @Override
                    public void onRegistrationSuccess(com.example.model.User user) {
                        // After registration, go back to login
                        showLoginScreen(stage);
                    }
                    @Override
                    public void onRegistrationFailure(String errorMessage) {
                        // Optionally handle registration failure
                    }
                },
                () -> showLoginScreen(stage)
            );
            loader.setController(controller);
            Parent root = loader.load();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Rejestracja");
            stage.show();
        } catch (Exception e) {
            showError("Błąd rejestracji", e.getMessage());
        }
    }

    /**
     * Show the main application after login
     */
    private void showMainApp(Stage stage) {
        // Main application layout
        mainLayout = new BorderPane();
        createTopNavigation();
        createMapView();
        createRightSidebar();
        Scene scene = new Scene(mainLayout, 1200, 800);
        stage.setTitle("Sports Events Organizer");
        stage.setScene(scene);
        stage.show();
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
        userMenu.getItems().addAll(profileItem, notificationsItem, chatItem, invitationsItem, new SeparatorMenuItem(), logoutItem);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topNav.getChildren().addAll(createEventBtn, myEventsBtn, calendarBtn, spacer, friendsMenu, userMenu);

        // Obsługa wylogowania
        logoutItem.setOnAction(e -> {
            isLoggedIn = false;
            currentUserId = -1;
            currentUsername = "";
            Stage stage = (Stage) mainLayout.getScene().getWindow();
            showLoginScreen(stage);
        });

        // TODO: Implement event handlers for all navigation buttons

        mainLayout.setTop(topNav);
    }

    /**
     * Create the central map view area
     */
    private void createMapView() {
        contentArea = new StackPane();
        contentArea.setPadding(new Insets(10));

        // Map placeholder (will be replaced with GMapsFX)
        mapView = new WebView();

        // Sample HTML for map placeholder
        mapView.getEngine().loadContent(
            "<html><body style='margin:0;padding:0;background:#e0e0e0;'>" +
            "<div style='display:flex;justify-content:center;align-items:center;height:100vh;'>" +
            "<h2>Interactive Map Placeholder</h2>" +
            "</div></body></html>"
        );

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

        // Placeholder data - will be populated from database
        eventsList.getItems().addAll(
            "Football - Central Park - 5pm",
            "Tennis - Lincoln Courts - Tomorrow",
            "Basketball - Community Center - 7pm",
            "Running - River Trail - Saturday 9am"
        );

        // TODO: Implement proper event items with details, join buttons etc.
        // This will be part of Michał's module for event listing and joining

        sidebar.getChildren().addAll(sidebarTitle, eventsList);
        mainLayout.setRight(sidebar);
    }

    /**
     * Show an event creation form
     */
    private void showCreateEventForm() {
        // TODO: Implement event creation UI
        // This will be part of Michał's module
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
