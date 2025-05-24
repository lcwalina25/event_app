package com.example;

import java.util.List;

import com.example.controller.FriendController;
import com.example.model.User;
import com.example.service.ChatService;
import com.example.service.FriendService;
import com.example.service.UserService;
import com.jfoenix.controls.JFXButton;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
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


    private ChatService chatService;
    private UserService userService;
    private FriendService friendService;
    private FriendController friendController;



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

        if (!isLoggedIn) {
            showLoginScreen(stage);
            return;
        }

        initializeServices();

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
        MenuItem inviteFriendItem = new MenuItem("Invite Friend");
        inviteFriendItem.setOnAction(e -> showFriendInvite()); // <- TO DODAĆ
        MenuItem friendsListItem = new MenuItem("Friends List");
        friendsListItem.setOnAction(e -> showFriendsList()); // (zrób analogicznie później)


        MenuButton friendsMenu = new MenuButton("Friends");
        friendsMenu.getItems().addAll(inviteFriendItem, friendsListItem);

        // Settings (user menu)
        MenuButton userMenu = new MenuButton(currentUsername);
        MenuItem profileItem = new MenuItem("Edit Profile");
        MenuItem notificationsItem = new MenuItem("Notifications");
        MenuItem chatItem = new MenuItem("Chat");
        chatItem.setOnAction(e -> showChat());
        MenuItem invitationsItem = new MenuItem("Invitations");
        invitationsItem.setOnAction(e -> showPendingRequests());
        MenuItem logoutItem = new MenuItem("Logout");
        userMenu.getItems().addAll(profileItem, notificationsItem, chatItem, invitationsItem, new SeparatorMenuItem(), logoutItem);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topNav.getChildren().addAll(createEventBtn, myEventsBtn, calendarBtn, spacer, friendsMenu, userMenu);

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
                // Tu robimy look-up usera po loginie
                // UserService userService = new UserService(); // zakładam że masz go dostępnego
                User target = userService.getUserByUsername(username);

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
                // TODO: Pokaż okno rozmowy z tym użytkownikiem
                System.out.println("Otwieranie chatu z: " + user.getUsername());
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
                // UserService userService = new UserService(); // zakładamy że istnieje
                User target = userService.getUserByUsername(username);

                if (target == null) {
                    feedback.setText("User not found.");
                    feedback.setTextFill(Color.RED);
                } else if (target.getId() == currentUserId) {
                    feedback.setText("You can't message yourself.");
                    feedback.setTextFill(Color.RED);
                } else {
                    // TODO: pokaż/rozpocznij rozmowę z tym userem
                    System.out.println("Rozpocznij czat z: " + target.getUsername());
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
     * Helper method to show error dialogs
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void initializeServices() {
        userService = new UserService();
        chatService = new ChatService(dbManager);
        friendService = new FriendService(dbManager);
        friendController = new FriendController(friendService);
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
