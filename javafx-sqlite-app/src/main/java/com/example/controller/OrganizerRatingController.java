package com.example.controller;

import java.util.List;

import com.example.model.Review;
import com.example.model.User;
import com.example.service.ReviewService;
import com.example.service.UserService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

/**
 * Controller for displaying organizer ratings and reviews
 */
public class OrganizerRatingController extends BaseController {

    @FXML
    private TextField searchField;
    @FXML
    private Label organizerNameLabel;
    @FXML
    private Label averageRatingLabel;
    @FXML
    private Label totalReviewsLabel;
    @FXML
    private HBox ratingStarsBox;
    @FXML
    private TableView<Review> reviewsTable;
    @FXML
    private TableColumn<Review, String> eventColumn;
    @FXML
    private TableColumn<Review, String> ratingColumn;
    @FXML
    private TableColumn<Review, String> commentColumn;
    @FXML
    private TableColumn<Review, String> dateColumn;
    private ReviewService reviewService;
    private UserService userService;
    private com.example.service.EventService eventService;
    private int currentUserId;

    /**
     * Initializes the controller and sets up the reviews table.
     */
    @FXML
    public void initialize() {
        setupTable();
    }

    @Override
    protected void initializeServices() {
        super.initializeServices();
        this.reviewService = new ReviewService(getDatabaseManager());
        this.userService = new UserService(getDatabaseManager());
        this.eventService = new com.example.service.EventService(getDatabaseManager());
    }

    /**
     * Configures the columns of the organizer reviews table.
     */
    private void setupTable() {
        eventColumn.setCellValueFactory(cellData -> {
            // Get event name by event ID
            String eventName = "";
            if (eventService != null) {
                com.example.model.Event event = eventService.getEventById(cellData.getValue().getEventId());
                if (event != null && event.getTitle() != null) {
                    eventName = event.getTitle();
                }
            }
            return new SimpleStringProperty(eventName);
        });

        ratingColumn
                .setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getRating() + "/5 ⭐"));

        commentColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getComment()));

        dateColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getCreatedAt() != null ? cellData.getValue().getCreatedAt().toLocalDate().toString()
                        : ""));

        // Disable column reordering
        eventColumn.setReorderable(false);
        ratingColumn.setReorderable(false);
        commentColumn.setReorderable(false);
        dateColumn.setReorderable(false);
    }

    @FXML
    private void handleSearch() {
        String searchText = searchField.getText().trim();
        if (searchText.isEmpty()) {
            return;
        }

        // Search for organizer by username
        User organizer = userService.getUserByUsername(searchText);
        if (organizer != null) {
            displayOrganizerRating(organizer);
        } else {
            showErrorMessage("Organizer not found", "No organizer found with username: " + searchText);
        }
    }

    /**
     * Displays the rating and reviews of the selected organizer.
     * @param organizer organizer to display
     */
    public void displayOrganizerRating(User organizer) {
        // Update organizer info
        organizerNameLabel.setText(organizer.getFullName() +
                " (@" + organizer.getUsername() + ")");

        // Get rating statistics
        double avgRating = reviewService.getOrganizerAverageRating(organizer.getId());
        int totalReviews = reviewService.getOrganizerReviewCount(organizer.getId());

        averageRatingLabel.setText(String.format("%.2f/5.00", avgRating));
        totalReviewsLabel.setText(totalReviews + " reviews");

        // Update star rating display
        updateStarRating(avgRating);

        // Load reviews
        List<Review> reviews = reviewService.getOrganizerReviews(organizer.getId());
        ObservableList<Review> reviewList = FXCollections.observableArrayList(reviews);
        reviewsTable.setItems(reviewList);
    }

    /**
     * Updates the star display based on the average rating.
     * @param rating average rating
     */
    private void updateStarRating(double rating) {
        ratingStarsBox.getChildren().clear();

        for (int i = 1; i <= 5; i++) {
            Label star = new Label();
            star.setStyle("-fx-font-size: 20px;");

            if (i <= rating) {
                star.setText("⭐");
            } else if (i - 0.5 <= rating) {
                star.setText("✨"); // Half star
            } else {
                star.setText("☆");
            }

            ratingStarsBox.getChildren().add(star);
        }
    }

    /**
     * Sets the currently logged-in user ID.
     * @param userId user identifier
     */
    public void setCurrentUserId(int userId) {
        this.currentUserId = userId;
    }

    /**
     * Handles returning to the main application view.
     */
    @FXML
    private void handleBackToMain() {
        try {
            loadScene("/com/example/view/MainView.fxml", "Sports Events App");
        } catch (Exception e) {
            showErrorMessage("Navigation Error", "Could not return to main view: " + e.getMessage());
        }
    }
}
