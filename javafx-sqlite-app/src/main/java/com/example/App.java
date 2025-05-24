package com.example;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.example.controller.ChatController;
import com.example.controller.CreateEventController;
import com.example.controller.FriendController;
import com.example.controller.LoginController;
import com.example.controller.RegisterController;
import com.example.model.Event;
import com.example.model.User;
import com.example.service.ChatService;
import com.example.service.EventService;
import com.example.service.FriendService;
import com.example.service.MapService;
import com.example.service.UserService;
import com.jfoenix.controls.JFXButton;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import javafx.stage.Modality;
import com.jfoenix.controls.*;


import com.example.controller.LoginController;
import com.example.controller.RegisterController;
import com.example.controller.EventDetailsController;

import com.example.service.MapService;
import com.example.model.Event;
import com.example.model.User;
import com.example.service.EventService;
import com.example.service.UserService;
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

    // Map service
    private MapService mapService;

    // User service
    private UserService userService;

    // UI components
    private BorderPane mainLayout;
    private WebView mapView;
    private ListView<String> eventsList;
    private StackPane contentArea;

    // Chat and friend services
    private ChatService chatService;
    private UserService userService;
    private FriendService friendService;
    private FriendController friendController;
    private ChatController chatController;

    // Authentication state
    private boolean isLoggedIn = false;
    private int currentUserId = -1;
    private String currentUsername = "";

    // Field to store the list of events - added at the class level
    private List<Event> eventsData = new ArrayList<>();

    @Override
    public void start(Stage stage) {
        dbManager = new DatabaseManager();
        eventService = new EventService(dbManager);
        mapService = new MapService();
        userService = new UserService(dbManager);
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

        // Initialize services and show main application
        initializeServices();
        showMainApp(stage);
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
                            // Initialize services and start main app
                            initializeServices();
                            showMainApp(stage);
                        }

                        @Override
                        public void onLoginFailure(String errorMessage) {
                            // Optionally handle login failure
                        }
                    },
                    () -> showRegisterScreen(stage));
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
                    () -> showLoginScreen(stage));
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

        // Create components
        createTopNavigation();
        createMapView();
        createRightSidebar();

        // Scene setup
        Scene scene = new Scene(mainLayout, 1200, 800);
        stage.setTitle("Sports Events Organizer");
        stage.setScene(scene);
        stage.show();

        // Load events from database immediately after showing main app
        updateEventsList(new HashMap<>());
    }

    /**
     * Create the top navigation bar
     */
    private void createTopNavigation() {
        HBox topNav = new HBox(20);
        topNav.setPadding(new Insets(10, 15, 10, 15));
        topNav.setStyle("-fx-background-color: #2196F3;");
        topNav.setAlignment(Pos.CENTER_LEFT); // Events section
        Button createEventBtn = new JFXButton("Create Event");
        Button myEventsBtn = new JFXButton("My Events");
        Button calendarBtn = new JFXButton("Calendar");

        // Add event handlers for buttons
        createEventBtn.setOnAction(e -> showCreateEventForm());
        myEventsBtn.setOnAction(e -> showMyEvents());
        calendarBtn.setOnAction(e -> showCalendar());

        // Friends section
        MenuItem inviteFriendItem = new MenuItem("Invite Friend");
        MenuItem friendsListItem = new MenuItem("Friends List");

        MenuButton friendsMenu = new MenuButton("Friends");
        friendsMenu.getItems().addAll(inviteFriendItem, friendsListItem);

        // Add event handlers for menu items
        inviteFriendItem.setOnAction(e -> showFriendInvite());
        friendsListItem.setOnAction(e -> showFriendsList()); // Settings (user menu)
        MenuButton userMenu = new MenuButton(currentUsername);
        MenuItem profileItem = new MenuItem("Edit Profile");
        MenuItem notificationsItem = new MenuItem("Notifications");
        MenuItem chatItem = new MenuItem("Chat");
        MenuItem invitationsItem = new MenuItem("Invitations");
        MenuItem logoutItem = new MenuItem("Logout");
        userMenu.getItems().addAll(profileItem, notificationsItem, chatItem, invitationsItem, new SeparatorMenuItem(),
                logoutItem);

        // Add event handlers for menu items
        profileItem.setOnAction(e -> showProfileEditor());
        notificationsItem.setOnAction(e -> showNotifications());
        chatItem.setOnAction(e -> showChat());
        invitationsItem.setOnAction(e -> showPendingRequests());
        logoutItem.setOnAction(e -> logout());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        topNav.getChildren().addAll(createEventBtn, myEventsBtn, calendarBtn, spacer, friendsMenu, userMenu);

        mainLayout.setTop(topNav);
    }

    /**
     * Create the central map view area
     */
    private void createMapView() {
        contentArea = new StackPane();
        contentArea.setPadding(new Insets(10)); // Map placeholder (will be replaced with GMapsFX)
        mapView = new WebView();

        // Load map with event markers
        mapView.getEngine().loadContent(
                mapService.addEventMarkersToMap(eventsData));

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
        filterBar.setStyle("-fx-background-color: #f5f5f5; -fx-border-color: #ddd; -fx-border-width: 0 0 1 0;"); // Sport
                                                                                                                 // discipline
                                                                                                                 // filter
        ComboBox<String> sportFilter = new ComboBox<>();
        sportFilter.setPromptText("Sport Type");
        sportFilter.getItems().addAll(com.example.util.SportTypeUtil.getSportTypes());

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
        datePicker.setPromptText("Event Date"); // Apply filters button
        Button applyFiltersBtn = new JFXButton("Apply Filters");
        applyFiltersBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");

        // Reset filters button
        Button resetFiltersBtn = new JFXButton("Reset");
        resetFiltersBtn.setStyle("-fx-background-color: #e0e0e0; -fx-text-fill: #333;");

        applyFiltersBtn.setOnAction(e -> {
            Map<String, Object> filters = new HashMap<>();
            if (sportFilter.getValue() != null && !sportFilter.getValue().isEmpty()) {
                filters.put("sportType", sportFilter.getValue());
            }
            if (skillFilter.getValue() != null && !skillFilter.getValue().isEmpty()) {
                filters.put("skillLevel", skillFilter.getValue());
            }
            filters.put("maxPrice", priceSlider.getValue());
            if (datePicker.getValue() != null) {
                filters.put("startDate", datePicker.getValue().atStartOfDay());
            }
            updateEventsList(filters);
        });

        resetFiltersBtn.setOnAction(e -> {
            sportFilter.getSelectionModel().clearSelection();
            skillFilter.getSelectionModel().clearSelection();
            priceSlider.setValue(50);
            datePicker.setValue(null);
            updateEventsList(new HashMap<>());
        });

        filterBar.getChildren().addAll(new Label("Filters:"), sportFilter, skillFilter,
                priceSlider, priceLabel, datePicker, applyFiltersBtn, resetFiltersBtn);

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
        sidebarTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;"); // Events list
        eventsList = new ListView<>();
        VBox.setVgrow(eventsList, Priority.ALWAYS);

        // Obsługa kliknięcia na event na liście
        eventsList.setOnMouseClicked(event -> {
            int selectedIdx = eventsList.getSelectionModel().getSelectedIndex();
            if (selectedIdx >= 0 && selectedIdx < eventsData.size()) {
                Event selectedEvent = eventsData.get(selectedIdx);
                // Przeładuj mapę na lokalizację eventu
                mapView.getEngine().loadContent(
                        mapService.initializeMapAtLocation(
                                selectedEvent.getLatitude(),
                                selectedEvent.getLongitude(),
                                MapService.DEFAULT_ZOOM_LEVEL));
                
                // Show event details dialog
                showEventDetails(selectedEvent);
            }
        });

        // TODO: Implement proper event items with details, join buttons etc.
        // This will be part of Michał's module for event listing and joining

        sidebar.getChildren().addAll(sidebarTitle, eventsList);
        mainLayout.setRight(sidebar);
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
            controller.setEventService(eventService);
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
        try {
            // Get user's events (both created and participating)
            List<Event> userEvents = new ArrayList<>();
            
            // Add events created by the user
            List<Event> createdEvents = eventService.getEventsByCreator(currentUserId);
            userEvents.addAll(createdEvents);
            
            // Add events the user is participating in but didn't create
            List<Event> participatingEvents = eventService.getEventsByParticipant(currentUserId);
            for (Event event : participatingEvents) {
                // Only add events that the user didn't create (to avoid duplicates)
                if (event.getCreatorId() != currentUserId) {
                    userEvents.add(event);
                }
            }
            
            // Create a dialog to display the events
            Stage dialog = new Stage();
            dialog.setTitle("My Events");
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(mainLayout.getScene().getWindow());
            
            VBox content = new VBox(10);
            content.setPadding(new Insets(20));
            content.setMinWidth(500);
            content.setMinHeight(400);
            
            Label titleLabel = new Label("My Events");
            titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
            
            // Create TabPane with "Created" and "Participating" tabs
            TabPane tabPane = new TabPane();
            tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
            VBox.setVgrow(tabPane, Priority.ALWAYS);
            
            // Tab for events created by the user
            Tab createdTab = new Tab("Created Events");
            ListView<Event> createdListView = new ListView<>();
            createdListView.getItems().addAll(createdEvents);
            createdListView.setCellFactory(lv -> new EventListCell());
            createdTab.setContent(createdListView);
            
            // Tab for events the user is participating in
            Tab participatingTab = new Tab("Participating Events");
            ListView<Event> participatingListView = new ListView<>();
            participatingListView.getItems().addAll(participatingEvents);
            participatingListView.setCellFactory(lv -> new EventListCell());
            participatingTab.setContent(participatingListView);
            
            tabPane.getTabs().addAll(createdTab, participatingTab);
            
            // Event handler for when an event is clicked
            createdListView.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2) { // Double click
                    Event selectedEvent = createdListView.getSelectionModel().getSelectedItem();
                    if (selectedEvent != null) {
                        showEventDetails(selectedEvent);
                        
                        // Refresh the lists after returning from event details
                        createdListView.getItems().clear();
                        createdListView.getItems().addAll(eventService.getEventsByCreator(currentUserId));
                        
                        participatingListView.getItems().clear();
                        participatingListView.getItems().addAll(eventService.getEventsByParticipant(currentUserId));
                    }
                }
            });
            
            participatingListView.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2) { // Double click
                    Event selectedEvent = participatingListView.getSelectionModel().getSelectedItem();
                    if (selectedEvent != null) {
                        showEventDetails(selectedEvent);
                        
                        // Refresh the lists after returning from event details
                        createdListView.getItems().clear();
                        createdListView.getItems().addAll(eventService.getEventsByCreator(currentUserId));
                        
                        participatingListView.getItems().clear();
                        participatingListView.getItems().addAll(eventService.getEventsByParticipant(currentUserId));
                    }
                }
            });
            
            // Close button
            Button closeButton = new Button("Close");
            closeButton.setOnAction(e -> dialog.close());
            HBox buttonBar = new HBox(10);
            buttonBar.setAlignment(Pos.CENTER_RIGHT);
            buttonBar.getChildren().add(closeButton);
            
            content.getChildren().addAll(titleLabel, new Separator(), tabPane, buttonBar);
            
            Scene scene = new Scene(content);
            dialog.setScene(scene);
            dialog.showAndWait();
        } catch (Exception e) {
            showError("Error", "Could not display events: " + e.getMessage());
            e.printStackTrace();
        }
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
        VBox invitePane = new VBox(15);
        invitePane.setPadding(new Insets(30));
        invitePane.setAlignment(Pos.TOP_CENTER);

        Label title = new Label("Invite a Friend");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter friend's username");

        Label feedback = new Label();
        feedback.setTextFill(Color.DARKGREEN);

        Button sendBtn = new JFXButton("Send Invitation");
        sendBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");

        sendBtn.setOnAction(e -> {
            String username = usernameField.getText().trim();

            if (username.isEmpty()) {
                feedback.setText("Please enter a username.");
                return;
            }

            try {
                // Use FriendController to search for user
                User target = friendController.searchUserByUsername(username);

                if (target == null) {
                    feedback.setText("User not found.");
                    feedback.setTextFill(Color.RED);
                } else if (target.getId() == currentUserId) {
                    feedback.setText("You cannot invite yourself.");
                    feedback.setTextFill(Color.RED);
                } else {
                    boolean sent = friendController.sendFriendRequest(currentUserId, target.getId());

                    if (sent) {
                        feedback.setText("Invitation sent to " + username + "!");
                        feedback.setTextFill(Color.DARKGREEN);
                        usernameField.clear();
                    } else {
                        feedback.setText("You already invited this user or you're already friends.");
                        feedback.setTextFill(Color.RED);
                    }
                }
            } catch (Exception ex) {
                feedback.setText("Error: " + ex.getMessage());
                feedback.setTextFill(Color.RED);
            }
        });

        invitePane.getChildren().addAll(title, usernameField, sendBtn, feedback);

        contentArea.getChildren().clear();
        contentArea.getChildren().add(invitePane);
    }

    /**
     * Show friends list
     */
    private void showFriendsList() {
        VBox friendsPane = new VBox(15);
        friendsPane.setPadding(new Insets(30));
        friendsPane.setAlignment(Pos.TOP_CENTER);

        Label title = new Label("Your Friends");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        VBox friendsListContainer = new VBox(10);
        friendsListContainer.setPrefWidth(400);

        // Załaduj dane z kontrolera
        friendController.loadFriendsList(friendsListContainer, currentUserId);

        friendsPane.getChildren().addAll(title, friendsListContainer);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(friendsPane);
    }

    /**
     * Show chat interface
     */
    private void showChat() {
        VBox chatPane = new VBox(20);
        chatPane.setPadding(new Insets(30));
        chatPane.setAlignment(Pos.TOP_CENTER);

        Label title = new Label("Chat");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // 🔹 Sekcja: Ostatnie rozmowy
        Label recentLabel = new Label("Recent Conversations:");
        ListView<HBox> recentList = new ListView<>();

        List<User> recent = chatService.getRecentConversations(currentUserId); // pobierz faktyczne dane

        for (User user : recent) {
            Label nameLabel = new Label(user.getUsername());
            Button openBtn = new JFXButton("Open");
            openBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
            openBtn.setOnAction(e -> {
                // Open real chat window with this user
                chatController.openChatWindow(currentUserId, user, (Stage) mainLayout.getScene().getWindow());
            });

            HBox row = new HBox(10, nameLabel, openBtn);
            row.setAlignment(Pos.CENTER_LEFT);
            recentList.getItems().add(row);
        }

        // 🔹 Sekcja: Nowa rozmowa
        Label newChatLabel = new Label("Start New Chat");
        TextField userInput = new TextField();
        userInput.setPromptText("Enter username");

        Button startChatBtn = new JFXButton("Start Chat");
        startChatBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        Label feedback = new Label();
        feedback.setTextFill(Color.DARKGREEN);

        startChatBtn.setOnAction(e -> {
            String username = userInput.getText().trim();
            if (username.isEmpty()) {
                feedback.setText("Please enter a username.");
                feedback.setTextFill(Color.RED);
                return;
            }

            try {
                // Use FriendController to search for user
                User target = friendController.searchUserByUsername(username);

                if (target == null) {
                    feedback.setText("User not found.");
                    feedback.setTextFill(Color.RED);
                } else if (target.getId() == currentUserId) {
                    feedback.setText("You can't message yourself.");
                    feedback.setTextFill(Color.RED);
                } else {
                    // Open real chat window with target user
                    chatController.openChatWindow(currentUserId, target, (Stage) mainLayout.getScene().getWindow());
                    feedback.setText("Chat opened with: " + target.getUsername());
                    feedback.setTextFill(Color.DARKGREEN);
                    userInput.clear();
                }
            } catch (Exception ex) {
                feedback.setText("Error: " + ex.getMessage());
                feedback.setTextFill(Color.RED);
            }
        });

        VBox newChatBox = new VBox(10, newChatLabel, userInput, startChatBtn, feedback);
        newChatBox.setAlignment(Pos.CENTER);

        chatPane.getChildren().addAll(title, recentLabel, recentList, newChatBox);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(chatPane);
    }

    private void showPendingRequests() {

        VBox requestPane = new VBox(15);
        requestPane.setPadding(new Insets(30));
        requestPane.setAlignment(Pos.TOP_CENTER);

        Label title = new Label("Friend Requests");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        VBox listContainer = new VBox(10);
        listContainer.setPrefWidth(400);

        // Załaduj dane przez kontroler
        friendController.loadPendingRequests(listContainer, currentUserId);

        requestPane.getChildren().addAll(title, listContainer);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(requestPane);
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
     * Initialize all services needed for the application
     */
    private void initializeServices() {
        userService = new UserService(dbManager);
        chatService = new ChatService(dbManager);
        friendService = new FriendService(dbManager);
        friendController = new FriendController(friendService);
        chatController = new ChatController(chatService, userService);

        // Set up chat opener callback for friend controller
        friendController.setChatOpener((userId, targetUser) -> {
            chatController.openChatWindow(userId, targetUser, (Stage) mainLayout.getScene().getWindow());
        });
    }

    /**
     * Update events list based on filters
     */
    private void updateEventsList(Map<String, Object> filters) {
        try {
            // Get events from service based on filters
            eventsData = eventService.searchEvents(filters);

            // Clear and update the list view
            eventsList.getItems().clear();
            for (Event event : eventsData) {
                eventsList.getItems().add(
                        event.getTitle() + " - " +
                                event.getLocationName() + " - " +
                                event.getEventDate());
            }

            // Przeładuj mapę z nowymi markerami
            mapView.getEngine().loadContent(
                    mapService.addEventMarkersToMap(eventsData));
        } catch (Exception e) {
            showError("Error loading events", e.getMessage());
        }
    }

    /**
     * Logout the current user
     */
    private void logout() {
        isLoggedIn = false;
        currentUserId = -1;
        currentUsername = "";

        // Return to login screen
        showLoginScreen((Stage) mainLayout.getScene().getWindow());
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
    
    /**
     * Show event details in a modal dialog
     * 
     * @param event The event to display details for
     */
    private void showEventDetails(Event event) {
        try {
            // Get the resource URL first to validate it exists
            java.net.URL resourceUrl = getClass().getResource("/com/example/view/EventDetails.fxml");
            if (resourceUrl == null) {
                throw new Exception("EventDetails.fxml resource not found in classpath");
            }
            
            FXMLLoader loader = new FXMLLoader(resourceUrl);
            Parent root = loader.load();
            
            EventDetailsController controller = loader.getController();
            // Set all necessary data before updating UI
            controller.setEventService(eventService);
            controller.setUserService(userService);  // Add UserService
            controller.setCurrentUserId(currentUserId);
            controller.setEvent(event);  // This should trigger UI update
            
            Stage dialog = new Stage();
            dialog.setTitle("Event Details");
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(mainLayout.getScene().getWindow());
            dialog.setScene(new Scene(root));
            
            // Refresh events list after dialog is closed
            dialog.setOnHidden(e -> updateEventsList(new HashMap<>()));
            
            dialog.showAndWait();
        } catch (Exception e) {
            showError("Error", "Could not open event details: " + e.getMessage());
            e.printStackTrace();
            
            // Fall back to the simplified view which doesn't rely on FXML
            showSimplifiedEventDetails(event);
        }
    }

    @Override
    public void stop() {
        // Close database connection when app closes
        if (dbManager != null) {
            dbManager.closeConnection();
        }
    }

    /**
     * Shows a simplified event details view when the FXML file cannot be loaded
     * 
     * @param event The event to display
     */
    private void showSimplifiedEventDetails(Event event) {
        // Create a simple VBox with labels for event details
        VBox content = new VBox(10);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: white;");
        
        Label titleLabel = new Label(event.getTitle());
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        Label dateLabel = new Label("Date: " + (event.getEventDate() != null ? 
            event.getEventDate().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : 
            "Not specified"));
            
        Label locationLabel = new Label("Location: " + event.getLocationName());
        Label descLabel = new Label(event.getDescription());
        descLabel.setWrapText(true);
         // Owner information
        User creator = null;
        if (event.getCreator() != null) {
            creator = event.getCreator();
        } else {
            for (User participant : event.getParticipants()) {
                if (participant.getId() == event.getCreatorId()) {
                    creator = participant;
                    break;
                }
            }
            if (creator == null) {
                creator = userService.getUserById(event.getCreatorId());
            }
        }
        Label ownerLabel = new Label("Event Owner: " + (creator != null ? creator.getUsername() : "Unknown"));
        ownerLabel.setStyle("-fx-font-weight: bold");

        // Participants information
        Label participantsLabel = new Label(event.getParticipantCount() + " participant" + 
                                         (event.getParticipantCount() != 1 ? "s" : ""));
        VBox participantsBox = new VBox(5);
        Label participantsTitle = new Label("Participants:");
        participantsTitle.setStyle("-fx-font-weight: bold");
        participantsBox.getChildren().add(participantsTitle);
        
        if (event.getParticipants() != null && !event.getParticipants().isEmpty()) {
            for (User participant : event.getParticipants()) {
                Label participantLabel = new Label(participant.getUsername());
                if (participant.getId() == event.getCreatorId()) {
                    participantLabel.setText(participant.getUsername() + " (Owner)");
                    participantLabel.setStyle("-fx-font-weight: bold");
                }
                participantsBox.getChildren().add(participantLabel);
            }
        } else {
            participantsBox.getChildren().add(new Label("No participants yet"));
        }

        Button joinButton = new Button("Join Event");
        joinButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        
        Button leaveButton = new Button("Leave Event");
        leaveButton.setStyle("-fx-background-color: #FF5722; -fx-text-fill: white;");
        
        Label statusLabel = new Label();
        
        // Check if current user is creator or participant
        boolean isCreator = event.getCreatorId() == currentUserId;
        boolean isParticipant = false;
        
        // Check if current user is a participant
        if (event.getParticipants() != null) {
            for (User participant : event.getParticipants()) {
                if (participant.getId() == currentUserId) {
                    isParticipant = true;
                    break;
                }
            }
        }
        
        // Set visibility and status based on participation
        if (isCreator) {
            statusLabel.setText("You are the creator of this event");
            joinButton.setVisible(false);
            leaveButton.setVisible(false);
        } else if (isParticipant) {
            statusLabel.setText("You are participating in this event");
            joinButton.setVisible(false);
            leaveButton.setVisible(true);
        } else {
            if (event.hasSpace()) {
                statusLabel.setText("Would you like to join this event?");
                joinButton.setVisible(true);
                leaveButton.setVisible(false);
            } else {
                statusLabel.setText("This event is full");
                joinButton.setVisible(false);
                leaveButton.setVisible(false);
            }
        }
        
        // Set button actions
        joinButton.setOnAction(e -> {
            boolean success = eventService.addParticipant(event.getId(), currentUserId);
            if (success) {
                // Refresh events list
                updateEventsList(new HashMap<>());
                // Close the dialog
                Stage stage = (Stage) content.getScene().getWindow();
                stage.close();
            }
        });
        
        leaveButton.setOnAction(e -> {
            boolean success = eventService.removeParticipant(event.getId(), currentUserId);
            if (success) {
                // Refresh events list
                updateEventsList(new HashMap<>());
                // Close the dialog
                Stage stage = (Stage) content.getScene().getWindow();
                stage.close();
            }
        });
        
        Button closeButton = new Button("Close");
        closeButton.setStyle("-fx-background-color: #e0e0e0;");
        closeButton.setOnAction(e -> ((Stage) content.getScene().getWindow()).close());
        
        HBox buttonBar = new HBox(10);
        buttonBar.setAlignment(Pos.CENTER_RIGHT);
        buttonBar.getChildren().addAll(joinButton, leaveButton, closeButton);
        
        content.getChildren().addAll(
            titleLabel,
            new Separator(),
            dateLabel, 
            locationLabel,
            new Label("Description:"),
            descLabel,
            new Separator(),
            new Label("Participants:"),
            participantsLabel,
            ownerLabel,
            new Separator(),
            participantsBox,
            statusLabel,
            new Separator(),
            buttonBar
        );
        
        Scene scene = new Scene(content, 400, 450);
        Stage dialog = new Stage();
        dialog.setTitle("Event Details");
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(mainLayout.getScene().getWindow());
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    /**
     * Custom ListCell for displaying event information in a ListView
     */
    private class EventListCell extends ListCell<Event> {
        @Override
        protected void updateItem(Event event, boolean empty) {
            super.updateItem(event, empty);
            
            if (empty || event == null) {
                setText(null);
                setGraphic(null);
            } else {
                VBox content = new VBox(5);
                content.setPadding(new Insets(5));
                
                Label titleLabel = new Label(event.getTitle());
                titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
                
                String dateText = event.getEventDate() != null ? 
                    event.getEventDate().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) :
                    "Date not specified";
                Label dateLabel = new Label("Date: " + dateText);
                
                Label locationLabel = new Label("Location: " + event.getLocationName());
                
                content.getChildren().addAll(titleLabel, dateLabel, locationLabel);
                
                setText(null);
                setGraphic(content);
            }
        }
    }

    public static void main(String[] args) {
        launch();
    }
}
