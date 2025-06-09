package com.example;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.example.controller.ChatController;
import com.example.controller.CreateEventController;
import com.example.controller.EventDetailsController;
import com.example.controller.FriendController;
import com.example.controller.LoginController;
import com.example.controller.NotificationsController;
import com.example.controller.OrganizerRatingController;
import com.example.controller.ProfileEditorController;
import com.example.controller.RegisterController;
import com.example.model.Event;
import com.example.model.User;
import com.example.service.ChatService;
import com.example.service.EventService;
import com.example.service.FriendService;
import com.example.service.MapService;
import com.example.service.NotificationService;
import com.example.service.UserService;
import com.example.service.UserStatisticsService;
import com.jfoenix.controls.JFXButton;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Separator;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.Slider;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.web.WebView;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Sports Events Organizer Application
 */
public class App extends Application {
    // Database manager
    private DatabaseManager dbManager;

    // Event service
    private EventService eventService;

    // User service
    private UserService userService;

    // Map service
    private MapService mapService;

    // UI components
    private BorderPane mainLayout;
    private WebView mapView;
    private ListView<String> eventsList;
    private StackPane contentArea;

    // Chat and friend services
    private ChatService chatService;
    private FriendService friendService;
    private NotificationService notificationService;
    private UserStatisticsService userStatisticsService;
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
        userService = new UserService(dbManager);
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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/view/login.fxml"));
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
                            checkAndNotifyUpcomingEvents(currentUserId);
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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/view/register.fxml"));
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
        Button organizerRatingsBtn = new JFXButton("Organizer Ratings");

        // Add event handlers for buttons
        createEventBtn.setOnAction(e -> showCreateEventForm());
        myEventsBtn.setOnAction(e -> showMyEvents());
        calendarBtn.setOnAction(e -> showCalendar());
        organizerRatingsBtn.setOnAction(e -> showOrganizerRatings());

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
        MenuItem myStatsItem = new MenuItem("My Statistics");
        MenuItem notificationsItem = new MenuItem("Notifications");
        MenuItem chatItem = new MenuItem("Chat");
        MenuItem invitationsItem = new MenuItem("Invitations");
        MenuItem logoutItem = new MenuItem("Logout");
        userMenu.getItems().addAll(profileItem, myStatsItem, notificationsItem, chatItem, invitationsItem, new SeparatorMenuItem(),
                logoutItem);

        // Add event handlers for menu items
        profileItem.setOnAction(e -> showProfileEditor());
        myStatsItem.setOnAction(e -> showMyStatistics());
        notificationsItem.setOnAction(e -> showNotifications());
        chatItem.setOnAction(e -> showChat());
        invitationsItem.setOnAction(e -> showPendingRequests());
        logoutItem.setOnAction(e -> logout());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        topNav.getChildren().addAll(createEventBtn, myEventsBtn, calendarBtn, organizerRatingsBtn, spacer, friendsMenu,
                userMenu);

        // Show red dot if there are unread notifications
        NotificationsController.updateNotificationBadgesStatic(
            notificationService, currentUserId, currentUsername, userMenu, notificationsItem);

        // Refresh badge every second
        javafx.animation.Timeline badgeTimeline = new javafx.animation.Timeline(
            new javafx.animation.KeyFrame(javafx.util.Duration.seconds(1),
                e -> NotificationsController.updateNotificationBadgesStatic(
                    notificationService, currentUserId, currentUsername, userMenu, notificationsItem))
        );
        badgeTimeline.setCycleCount(javafx.animation.Animation.INDEFINITE);
        badgeTimeline.play();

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
        sportFilter.getItems().add("Sport Type");
        sportFilter.getItems().addAll(com.example.util.SportTypeUtil.getSportTypes());
        sportFilter.getSelectionModel().selectFirst();

        // Skill level filter
        ComboBox<String> skillFilter = new ComboBox<>();
        skillFilter.getItems().add("Skill Level");
        skillFilter.getItems().addAll("Beginner", "Intermediate", "Advanced", "Professional");
        skillFilter.getSelectionModel().selectFirst();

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
            if (sportFilter.getValue() != null && !sportFilter.getValue().equals("Sport Type")) {
                filters.put("sportType", sportFilter.getValue());
            }
            if (skillFilter.getValue() != null && !skillFilter.getValue().equals("Skill Level")) {
                filters.put("skillLevel", skillFilter.getValue());
            }
            filters.put("maxPrice", priceSlider.getValue());
            if (datePicker.getValue() != null) {
                filters.put("startDate", datePicker.getValue().atStartOfDay());
            }
            updateEventsList(filters);
        });

        resetFiltersBtn.setOnAction(e -> {
            sportFilter.getSelectionModel().selectFirst();
            skillFilter.getSelectionModel().selectFirst();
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
        VBox.setVgrow(eventsList, Priority.ALWAYS); // Obsługa kliknięcia na event na liście
        eventsList.setOnMouseClicked(event -> {
            int selectedIdx = eventsList.getSelectionModel().getSelectedIndex();
            if (selectedIdx >= 0 && selectedIdx < eventsData.size()) {
                Event selectedEvent = eventsData.get(selectedIdx);

                // Przywróć widok mapy jeśli jesteśmy w innym widoku (np. kalendarz)
                restoreMapView();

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

            // Create a deletion callback that will refresh both lists when an event is deleted
            EventDetailsController.EventDeletionCallback deletionCallback = eventId -> {
                // Refresh both lists
                List<Event> updatedCreatedEvents = eventService.getEventsByCreator(currentUserId);
                List<Event> updatedParticipatingEvents = eventService.getEventsByParticipant(currentUserId);

                // Update the UI on the JavaFX thread
                javafx.application.Platform.runLater(() -> {
                    createdListView.getItems().clear();
                    createdListView.getItems().addAll(updatedCreatedEvents);

                    participatingListView.getItems().clear();
                    participatingListView.getItems().addAll(updatedParticipatingEvents);
                });
            };

            tabPane.getTabs().addAll(createdTab, participatingTab); // Event handler for when an event is clicked
            createdListView.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2) { // Double click
                    Event selectedEvent = createdListView.getSelectionModel().getSelectedItem();
                    if (selectedEvent != null) {
                        // Keep the My Events dialog open - removed dialog.close()

                        // Restore map view and focus on event location
                        restoreMapView();
                        mapView.getEngine().loadContent(
                                mapService.initializeMapAtLocation(
                                        selectedEvent.getLatitude(),
                                        selectedEvent.getLongitude(),
                                        MapService.DEFAULT_ZOOM_LEVEL));

                        // Show event details with the deletion callback
                        showEventDetails(selectedEvent, deletionCallback);
                    }
                }
            });

            participatingListView.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2) { // Double click
                    Event selectedEvent = participatingListView.getSelectionModel().getSelectedItem();
                    if (selectedEvent != null) {
                        // Close the My Events dialog first
                        dialog.close();

                        // Restore map view and focus on event location
                        restoreMapView();
                        mapView.getEngine().loadContent(
                                mapService.initializeMapAtLocation(
                                        selectedEvent.getLatitude(),
                                        selectedEvent.getLongitude(),
                                        MapService.DEFAULT_ZOOM_LEVEL));

                        // Show event details with the deletion callback
                        showEventDetails(selectedEvent, deletionCallback);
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
        VBox calendarPane = new VBox(15);
        calendarPane.setPadding(new Insets(20));
        calendarPane.setAlignment(Pos.TOP_CENTER);

        // Header with title and home button
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("Event Calendar");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        // Spacer to push home button to the right
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button homeButton = new JFXButton("🏠 Home");
        homeButton.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; -fx-font-size: 14px;");
        homeButton.setOnAction(e -> restoreMapView());

        headerBox.getChildren().addAll(titleLabel, spacer, homeButton);

        // Calendar header with month navigation
        HBox monthNavBar = new HBox(15);
        monthNavBar.setAlignment(Pos.CENTER);

        // Month and year selection
        java.time.YearMonth currentYearMonth = java.time.YearMonth.now();
        Label monthYearLabel = new Label(currentYearMonth.getMonth().toString() + " " + currentYearMonth.getYear());
        monthYearLabel.setStyle("-fx-font-size: 18px;");

        Button prevMonthBtn = new JFXButton("◀");
        Button nextMonthBtn = new JFXButton("▶");

        monthNavBar.getChildren().addAll(prevMonthBtn, monthYearLabel, nextMonthBtn);

        // Day of week headers
        HBox daysOfWeekHeader = new HBox();
        daysOfWeekHeader.setAlignment(Pos.CENTER);
        for (java.time.DayOfWeek day : java.time.DayOfWeek.values()) {
            Label dayLabel = new Label(day.toString().substring(0, 3));
            dayLabel.setPrefWidth(100);
            dayLabel.setAlignment(Pos.CENTER);
            dayLabel.setStyle("-fx-font-weight: bold; -fx-padding: 5px;");
            daysOfWeekHeader.getChildren().add(dayLabel);
        }

        // Calendar grid
        javafx.scene.layout.GridPane calendarGrid = new javafx.scene.layout.GridPane();
        calendarGrid.setHgap(5);
        calendarGrid.setVgap(5);
        calendarGrid.setAlignment(Pos.CENTER);

        // Populate calendar
        updateCalendarGrid(calendarGrid, currentYearMonth);

        // Use a wrapper to make currentYearMonth effectively final
        final java.time.YearMonth[] currentMonth = { currentYearMonth };

        // Month navigation logic
        prevMonthBtn.setOnAction(e -> {
            currentMonth[0] = currentMonth[0].minusMonths(1);
            monthYearLabel.setText(currentMonth[0].getMonth().toString() + " " + currentMonth[0].getYear());
            updateCalendarGrid(calendarGrid, currentMonth[0]);
        });

        nextMonthBtn.setOnAction(e -> {
            currentMonth[0] = currentMonth[0].plusMonths(1);
            monthYearLabel.setText(currentMonth[0].getMonth().toString() + " " + currentMonth[0].getYear());
            updateCalendarGrid(calendarGrid, currentMonth[0]);
        });

        calendarPane.getChildren().addAll(headerBox, monthNavBar, daysOfWeekHeader, calendarGrid);

        contentArea.getChildren().clear();
        contentArea.getChildren().add(calendarPane);
    }

    /**
     * Update the calendar grid for the given month
     *
     * @param calendarGrid The grid to update
     * @param yearMonth    The year and month to display
     */
    private void updateCalendarGrid(javafx.scene.layout.GridPane calendarGrid, java.time.YearMonth yearMonth) {
        // Clear existing content
        calendarGrid.getChildren().clear();

        // Get days in month
        int daysInMonth = yearMonth.lengthOfMonth();

        // Get the day of week for the first day of the month (0 = Monday, 6 = Sunday)
        java.time.LocalDate firstDay = yearMonth.atDay(1);
        int firstDayOfWeek = firstDay.getDayOfWeek().getValue() % 7;

        // Create a map for events by day
        Map<Integer, List<Event>> eventsByDay = new HashMap<>();

        // Get all events for this month
        Map<String, Object> filters = new HashMap<>();
        filters.put("startDate", yearMonth.atDay(1).atStartOfDay());
        filters.put("endDate", yearMonth.atEndOfMonth().atTime(23, 59, 59));
        List<Event> monthEvents = eventService.searchEvents(filters);

        // Group events by day of month - only include events that actually fall in this
        // month/year
        for (Event event : monthEvents) {
            if (event.getEventDate() != null) {
                java.time.LocalDate eventDate = event.getEventDate().toLocalDate();
                // Check if event is actually in the calendar month/year we're displaying
                if (eventDate.getYear() == yearMonth.getYear() &&
                        eventDate.getMonth() == yearMonth.getMonth()) {
                    int day = eventDate.getDayOfMonth();
                    if (!eventsByDay.containsKey(day)) {
                        eventsByDay.put(day, new ArrayList<>());
                    }
                    eventsByDay.get(day).add(event);
                }
            }
        }

        // Populate the grid with day cells
        int row = 0;
        int col = firstDayOfWeek;

        for (int day = 1; day <= daysInMonth; day++) {
            VBox dayCell = new VBox(5);
            dayCell.setPadding(new Insets(5));
            dayCell.setPrefSize(100, 100);
            dayCell.setStyle("-fx-border-color: #ccc; -fx-border-width: 0.5px;");

            // Day number label
            Label dayLabel = new Label(String.valueOf(day));
            dayLabel.setStyle("-fx-font-weight: bold;");
            dayCell.getChildren().add(dayLabel);

            // Add events for this day
            if (eventsByDay.containsKey(day)) {
                VBox eventsContainer = new VBox(2);
                eventsContainer.setPrefHeight(80);

                // Add each event as a label
                int count = 0;
                for (Event event : eventsByDay.get(day)) {
                    if (count < 3) { // Show only 3 events max per cell
                        HBox eventRow = new HBox(3);
                        eventRow.setStyle(
                                "-fx-background-color: #e3f2fd; -fx-padding: 2px; -fx-background-radius: 2px;");

                        Label eventLabel = new Label(event.getTitle());
                        eventLabel.setStyle("-fx-font-size: 10px;");
                        eventRow.getChildren().add(eventLabel);
                        eventRow.setOnMouseClicked(e -> {
                            // Show event details without changing the calendar view
                            showEventDetails(event);
                        });
                        eventsContainer.getChildren().add(eventRow);
                        count++;
                    } else {
                        // If more than 3 events, show a "more" indicator
                        Label moreLabel = new Label("+" + (eventsByDay.get(day).size() - 3) + " more");
                        moreLabel.setStyle("-fx-font-size: 9px; -fx-text-fill: #666;");
                        eventsContainer.getChildren().add(moreLabel);
                        break;
                    }
                }
                dayCell.getChildren().add(eventsContainer);
            }

            // Add cell to grid
            calendarGrid.add(dayCell, col, row);

            // Move to the next day
            col++;
            if (col > 6) {
                col = 0;
                row++;
            }
        }
    } // This method was removed to resolve conflict - functionality moved to the
      // other showEventDetails method

    /**
     * Show friend invitations interface
     */
    private void showFriendInvite() {
        VBox invitePane = new VBox(15);
        invitePane.setPadding(new Insets(30));
        invitePane.setAlignment(Pos.TOP_CENTER);

        // Header with title and home button
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Invite a Friend");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Spacer to push home button to the right
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button homeButton = new JFXButton("🏠 Home");
        homeButton.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; -fx-font-size: 14px;");
        homeButton.setOnAction(e -> restoreMapView());

        headerBox.getChildren().addAll(title, spacer, homeButton);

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

        invitePane.getChildren().addAll(headerBox, usernameField, sendBtn, feedback);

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

        // Header with title and home button
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Your Friends");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Spacer to push home button to the right
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button homeButton = new JFXButton("🏠 Home");
        homeButton.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; -fx-font-size: 14px;");
        homeButton.setOnAction(e -> restoreMapView());

        headerBox.getChildren().addAll(title, spacer, homeButton);

        VBox friendsListContainer = new VBox(10);
        friendsListContainer.setPrefWidth(400);

        // Załaduj dane z kontrolera
        friendController.loadFriendsList(friendsListContainer, currentUserId);

        friendsPane.getChildren().addAll(headerBox, friendsListContainer);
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

        // Header with title and home button
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Chat");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Spacer to push home button to the right
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button homeButton = new JFXButton("🏠 Home");
        homeButton.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; -fx-font-size: 14px;");
        homeButton.setOnAction(e -> restoreMapView());

        headerBox.getChildren().addAll(title, spacer, homeButton);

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

        chatPane.getChildren().addAll(headerBox, recentLabel, recentList, newChatBox);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(chatPane);
    }

    private void showPendingRequests() {
        VBox requestPane = new VBox(15);
        requestPane.setPadding(new Insets(30));
        requestPane.setAlignment(Pos.TOP_CENTER);

        // Header with title and home button
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Friend Requests");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Spacer to push home button to the right
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button homeButton = new JFXButton("🏠 Home");
        homeButton.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; -fx-font-size: 14px;");
        homeButton.setOnAction(e -> restoreMapView());

        headerBox.getChildren().addAll(title, spacer, homeButton);

        VBox listContainer = new VBox(10);
        listContainer.setPrefWidth(400);

        // Załaduj dane przez kontroler
        friendController.loadPendingRequests(listContainer, currentUserId);

        requestPane.getChildren().addAll(headerBox, listContainer);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(requestPane);
    }

    /**
     * Show notifications panel
     */
    private void showNotifications() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/view/Notifications.fxml"));
            Parent root = loader.load();
            NotificationsController controller = loader.getController();
            controller.setData(notificationService, currentUserId, v -> restoreMapView());
            contentArea.getChildren().clear();
            contentArea.getChildren().add(root);
        } catch (Exception e) {
            showError("Error", "Could not load notifications view: " + e.getMessage());
        }
    }

    /**
     * Show organizer ratings interface
     */
    private void showOrganizerRatings() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/view/OrganizerRating.fxml"));
            Parent root = loader.load();

            OrganizerRatingController controller = loader.getController();
            controller.setCurrentUserId(currentUserId);

            Stage dialog = new Stage();
            dialog.setTitle("Organizer Ratings");
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(mainLayout.getScene().getWindow());
            dialog.setScene(new Scene(root));
            dialog.showAndWait();
        } catch (Exception e) {
            showError("Error", "Could not open organizer ratings: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Show current user's statistics
     */
    private void showMyStatistics() {
        VBox statsPane = new VBox(20);
        statsPane.setPadding(new Insets(30));
        statsPane.setAlignment(Pos.TOP_CENTER);

        // Header with title and home button
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("My Statistics");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #1976D2;");

        // Spacer to push home button to the right
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button homeButton = new JFXButton("🏠 Home");
        homeButton.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; -fx-font-size: 14px;");
        homeButton.setOnAction(e -> restoreMapView());

        headerBox.getChildren().addAll(title, spacer, homeButton);

        // Statistics container
        VBox statsContainer = new VBox(15);
        statsContainer.setMaxWidth(500);
        statsContainer.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; -fx-border-width: 1; -fx-border-radius: 8; -fx-padding: 20;");

        try {
            if (userStatisticsService != null) {
                Map<String, Object> stats = userStatisticsService.getUserStatistics(currentUserId);

                // Create styled statistics cards
                addStatisticCard(statsContainer, "📅 Events Participated", stats.get("eventsParticipated").toString(), "#4CAF50");
                addStatisticCard(statsContainer, "🎯 Events Created", stats.get("eventsCreated").toString(), "#2196F3");
                addStatisticCard(statsContainer, "👥 Friends", stats.get("friendsCount").toString(), "#FF9800");
                addStatisticCard(statsContainer, "🏆 Favorite Sport", stats.get("favoriteSport").toString(), "#9C27B0");

                double avgRating = (Double) stats.get("averageRating");
                if (avgRating > 0) {
                    addStatisticCard(statsContainer, "⭐ Average Rating Given", String.format("%.1f", avgRating), "#FFC107");
                }

                double orgRating = (Double) stats.get("organizerRating");
                if (orgRating > 0) {
                    addStatisticCard(statsContainer, "⭐ Organizer Rating", String.format("%.1f", orgRating), "#E91E63");
                }

                addStatisticCard(statsContainer, "💬 Total Reviews Given", stats.get("totalReviews").toString(), "#607D8B");

            } else {
                Label errorLabel = new Label("Statistics service not available");
                errorLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #f44336;");
                statsContainer.getChildren().add(errorLabel);
            }
        } catch (Exception e) {
            Label errorLabel = new Label("Error loading statistics: " + e.getMessage());
            errorLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #f44336;");
            statsContainer.getChildren().add(errorLabel);
            System.err.println("Error loading user statistics: " + e.getMessage());
        }

        statsPane.getChildren().addAll(headerBox, statsContainer);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(statsPane);
    }

    /**
     * Helper method to add a styled statistic card
     */
    private void addStatisticCard(VBox container, String label, String value, String color) {
        HBox card = new HBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(12));
        card.setStyle("-fx-background-color: " + color + "20; -fx-border-color: " + color + "; -fx-border-width: 1; -fx-border-radius: 5;");

        Label statLabel = new Label(label);
        statLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #333;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        card.getChildren().addAll(statLabel, spacer, valueLabel);
        container.getChildren().add(card);
    }

    /**
     * Display user profile editing form
     */
    private void showProfileEditor() {
        try{
            Node currentContent = mainLayout.getCenter();
            Node currentNode = mainLayout.getCenter();
            com.example.model.User currentUser = userService.getUserById(currentUserId);

            if(currentUser == null){
                showError("Error", "User not found");
                return;
            }
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/view/ProfileEditor.fxml"));

            ProfileEditorController controller = new ProfileEditorController(
                dbManager,
                currentUser,
                new ProfileEditorController.ProfileUpdateCallback() {
                    @Override
                    public void onProfileUpdated(com.example.model.User updatedUser) {
                        currentUsername = updatedUser.getUsername();

                        showSuccessAlert("Profile Updated", "Your profile has been updated successfully.");

                        mainLayout.setCenter(currentNode);
                    }
                    @Override
                    public void onCancel() {
                        mainLayout.setCenter(currentContent);
                    }
                }
            );
            loader.setController(controller);

            Parent profileEditor = loader.load();

            mainLayout.setCenter(profileEditor);
            } catch (Exception e) {
                showError("Error", "Could not open profile editor: " + e.getMessage());
            }
    }


    /**
     * Check for events the user participates in and notify if any are tomorrow
     */
    private void checkAndNotifyUpcomingEvents(int userId) {
        List<Event> events = eventService.getEventsByParticipant(userId);
        java.time.LocalDate tomorrow = java.time.LocalDate.now().plusDays(1);
        for (Event event : events) {
            if (event.getEventDate() != null && event.getEventDate().toLocalDate().isEqual(tomorrow)) {
                // Check if notification already exists for this event and user
                boolean alreadyNotified = false;
                List<com.example.model.Notification> notifications = notificationService.getNotificationsForUser(userId);
                for (com.example.model.Notification n : notifications) {
                    if ("EVENT_REMINDER".equals(n.getType()) && n.getRelatedId() != null
                        && n.getRelatedId() == event.getId()) {
                        alreadyNotified = true;
                        break;
                    }
                }
                if (!alreadyNotified) {
                    com.example.model.Notification notification = new com.example.model.Notification();
                    notification.setUserId(userId);
                    notification.setType("EVENT_REMINDER");
                    notification.setContent("Tomorrow you have an event: " + event.getTitle());
                    notification.setRelatedId(event.getId());
                    notification.setRead(false);
                    notification.setCreatedAt(java.time.LocalDateTime.now());
                    notificationService.addNotification(notification);
                }
            }
        }
    }

    /**
     * Initialize all services needed for the application
     */
    private void initializeServices() {
        userService = new UserService(dbManager);
        chatService = new ChatService(dbManager);
        friendService = new FriendService(dbManager);
        notificationService = new NotificationService(dbManager);
        userStatisticsService = new UserStatisticsService(dbManager);
        friendController = new FriendController(friendService, notificationService, userStatisticsService);
        chatController = new ChatController(chatService, userService, notificationService);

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

    private void showSuccessAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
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
        showEventDetails(event, null);
    }

    /**
     * Show event details in a modal dialog with a deletion callback
     *
     * @param event The event to display details for
     * @param deletionCallback Callback to invoke when an event is deleted
     */
    private void showEventDetails(Event event, EventDetailsController.EventDeletionCallback deletionCallback) {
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
            controller.setUserService(userService); // Set UserService first
            controller.setEventService(eventService);
            controller.setReviewService(new com.example.service.ReviewService(dbManager));
            controller.setUserStatisticsService(userStatisticsService); // Add statistics service
            controller.setCurrentUserId(currentUserId);
            controller.setEvent(event); // This should trigger UI update

            // Set the deletion callback
            if (deletionCallback != null) {
                controller.setDeletionCallback(deletionCallback);
            }

            // Make sure the controller is properly initialized
            System.out.println("Event details being shown for: " + event.getTitle());

            Stage dialog = new Stage();
            dialog.setTitle("Event Details");
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(mainLayout.getScene().getWindow());
            dialog.setScene(new Scene(root));

            // Refresh events list after dialog is closed
            dialog.setOnHidden(e -> updateEventsList(new HashMap<>()));

            // Make sure to show the dialog
            dialog.show();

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
        // Create a dialog to show event details
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(mainLayout.getScene().getWindow());
        dialog.setTitle("Event Details");

        VBox detailsPane = new VBox(15);
        detailsPane.setPadding(new Insets(20));
        detailsPane.setMinWidth(400);
        detailsPane.setStyle("-fx-background-color: white;");

        // Event title
        Label titleLabel = new Label(event.getTitle());
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Event details
        VBox detailsBox = new VBox(10);

        Label sportTypeLabel = new Label("Sport: " + event.getSportType());
        Label skillLevelLabel = new Label("Skill Level: " +
                (event.getSkillLevel() != null ? event.getSkillLevel() : "Any"));
        Label dateLabel = new Label("Date: " +
                (event.getEventDate() != null
                        ? event.getEventDate().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                        : "Not specified"));
        Label locationLabel = new Label("Location: " + event.getLocationName());
        Label priceLabel = new Label("Price: $" + event.getPrice());

        detailsBox.getChildren().addAll(
                sportTypeLabel, skillLevelLabel, dateLabel, locationLabel, priceLabel);

        // Description
        Label descriptionTitle = new Label("Description:");
        descriptionTitle.setStyle("-fx-font-weight: bold;");
        Label descriptionText = new Label(event.getDescription());
        descriptionText.setWrapText(true);

        // Owner information
        User creator = null;
        if (event.getCreator() != null) {
            creator = event.getCreator();
        } else {
            if (event.getParticipants() != null) {
                for (User participant : event.getParticipants()) {
                    if (participant.getId() == event.getCreatorId()) {
                        creator = participant;
                        break;
                    }
                }
            }
            if (creator == null) {
                creator = userService.getUserById(event.getCreatorId());
            }
        }
        Label ownerLabel = new Label("Event Owner: " + (creator != null ? creator.getUsername() : "Unknown"));
        ownerLabel.setStyle("-fx-font-weight: bold");

        // Participants information
        int currentParticipants = 0;
        if (event.getParticipants() != null) {
            currentParticipants = event.getParticipants().size();
        } else {
            currentParticipants = eventService.getEventParticipants(event.getId()).size();
        }

        Label participantsLabel = new Label("Participants: " + currentParticipants +
                (event.getMaxParticipants() > 0 ? " / " + event.getMaxParticipants() : ""));

        VBox participantsBox = new VBox(5);
        Label participantsTitle = new Label("Participants:");
        participantsTitle.setStyle("-fx-font-weight: bold");
        participantsBox.getChildren().add(participantsTitle);

        List<User> participants = event.getParticipants();
        if (participants == null || participants.isEmpty()) {
            participants = eventService.getEventParticipants(event.getId());
        }

        if (participants != null && !participants.isEmpty()) {
            for (User participant : participants) {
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

        // Action buttons
        HBox actionButtons = new HBox(10);
        actionButtons.setAlignment(Pos.CENTER);

        // Check if current user is creator or participant
        boolean isCreator = event.getCreatorId() == currentUserId;
        boolean isParticipant = eventService.isParticipating(event.getId(), currentUserId);

        Button joinLeaveBtn = new JFXButton(isParticipant ? "Leave Event" : "Join Event");
        joinLeaveBtn.setStyle(isParticipant
                ? "-fx-background-color: #f44336; -fx-text-fill: white;"
                : "-fx-background-color: #4CAF50; -fx-text-fill: white;");

        // Hide join/leave button for event creator
        if (isCreator) {
            joinLeaveBtn.setVisible(false);
            Label statusLabel = new Label("You are the creator of this event");
            statusLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #666;");
            actionButtons.getChildren().add(statusLabel);
        } else {
            joinLeaveBtn.setOnAction(e -> {
                boolean success;
                if (eventService.isParticipating(event.getId(), currentUserId)) {
                    success = eventService.leaveEvent(event.getId(), currentUserId);
                    if (success) {
                        joinLeaveBtn.setText("Join Event");
                        joinLeaveBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
                        // Refresh events list
                        updateEventsList(new HashMap<>());
                    }
                } else {
                    success = eventService.joinEvent(event.getId(), currentUserId);
                    if (success) {
                        joinLeaveBtn.setText("Leave Event");
                        joinLeaveBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
                        // Refresh events list
                        updateEventsList(new HashMap<>());
                    }
                }
                // Update participants count
                int newCount = eventService.getEventParticipants(event.getId()).size();
                participantsLabel.setText("Participants: " + newCount +
                        (event.getMaxParticipants() > 0 ? " / " + event.getMaxParticipants() : ""));
            });
            actionButtons.getChildren().add(joinLeaveBtn);
        }

        Button closeBtn = new JFXButton("Close");
        closeBtn.setOnAction(e -> dialog.close());
        actionButtons.getChildren().add(closeBtn);

        // Add all elements to main pane
        detailsPane.getChildren().addAll(
                titleLabel,
                detailsBox,
                new Separator(),
                descriptionTitle,
                descriptionText,
                new Separator(),
                ownerLabel,
                participantsLabel,
                participantsBox,
                new Separator(),
                actionButtons);

        // Set up scene and show dialog
        Scene scene = new Scene(detailsPane);
        dialog.setScene(scene);

        // Refresh events list after dialog is closed
        dialog.setOnHidden(e -> updateEventsList(new HashMap<>()));

        dialog.showAndWait();
    }

    /**
     * Custom ListCell for displaying event information in a ListView
     */
    private static class EventListCell extends ListCell<Event> {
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

                String dateText = event.getEventDate() != null
                        ? event.getEventDate().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                        : "Date not specified";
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

    /**
     * Restore the map view in the content area
     */
    private void restoreMapView() {
        // Clear current content
        contentArea.getChildren().clear();

        // Recreate map container with filter bar
        HBox filterBar = createFilterBar();
        VBox mapContainer = new VBox(10);
        mapContainer.getChildren().addAll(filterBar, mapView);
        VBox.setVgrow(mapView, Priority.ALWAYS);

        // Add map container back to content area
        contentArea.getChildren().add(mapContainer);
    }
}
