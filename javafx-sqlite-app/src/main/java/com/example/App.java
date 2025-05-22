package com.example;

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

    // Authentication state
    private boolean isLoggedIn = false;
    private int currentUserId = -1;
    private String currentUsername = "";

    @Override
    public void start(Stage stage) {
        // Initialize database manager
        dbManager = new DatabaseManager();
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

    TextField friendInput = new TextField();
    friendInput.setPromptText("Enter username or email");

    Button sendInviteBtn = new JFXButton("Send Invitation");
    sendInviteBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");

    Label feedbackLabel = new Label();
    feedbackLabel.setTextFill(Color.DARKGREEN);

    sendInviteBtn.setOnAction(e -> {
        String friend = friendInput.getText().trim();
        if (friend.isEmpty()) {
            feedbackLabel.setText("Please enter a username or email.");
        } else {
            // TODO: Add real invitation logic (call to service)
            feedbackLabel.setText("Invitation sent to: " + friend);
            friendInput.clear();
        }
    });

    invitePane.getChildren().addAll(title, friendInput, sendInviteBtn, feedbackLabel);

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

    ListView<HBox> friendsList = new ListView<>();

    // Sample placeholder data — zastąpisz prawdziwymi danymi z bazy
    String[] sampleFriends = {"kuba99", "marta_pro", "ziutek", "basia321"};

    for (String friendName : sampleFriends) {
        Label nameLabel = new Label(friendName);
        Button messageBtn = new JFXButton("Message");
        Button removeBtn = new JFXButton("Remove");

        messageBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        removeBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");

        messageBtn.setOnAction(e -> {
            // TODO: Open chat with this friend
            System.out.println("Chat with " + friendName);
        });

        removeBtn.setOnAction(e -> {
            // TODO: Remove friend logic
            System.out.println("Removed " + friendName);
        });

        HBox row = new HBox(10, nameLabel, messageBtn, removeBtn);
        row.setAlignment(Pos.CENTER_LEFT);
        friendsList.getItems().add(row);
    }

    friendsPane.getChildren().addAll(title, friendsList);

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

    // TODO: Pobierz faktycznych użytkowników z chatService
    // List<User> recent = chatService.getRecentConversations(currentUserId);
    String[] recentUsernames = {"marta_pro", "ziutek", "arek12"};

    for (String name : recentUsernames) {
        Label nameLabel = new Label(name);
        Button openBtn = new JFXButton("Open");
        openBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        openBtn.setOnAction(e -> {
            // TODO: Otwórz widok rozmowy z tym userem
            System.out.println("Otwieranie chatu z: " + name);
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
        } else {
            // TODO: Sprawdź czy użytkownik istnieje, zacznij rozmowę
            feedback.setText("New chat with: " + username);
            System.out.println("Rozpocznij czat z: " + username);
        }
    });

    VBox newChatBox = new VBox(10, newChatLabel, userInput, startChatBtn, feedback);
    newChatBox.setAlignment(Pos.CENTER);

    // Dodaj wszystko do layoutu
    chatPane.getChildren().addAll(title, recentLabel, recentList, newChatBox);

    contentArea.getChildren().clear();
    contentArea.getChildren().add(chatPane);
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
