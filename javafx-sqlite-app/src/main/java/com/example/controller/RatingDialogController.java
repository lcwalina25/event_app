package com.example.controller;

import com.example.model.Event;
import com.example.model.Review;
import com.example.service.ReviewService;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Controller for the rating dialog
 */
public class RatingDialogController {

    @FXML
    private Label eventNameLabel;
    private ToggleGroup ratingGroup;
    @FXML
    private ToggleButton star1;
    @FXML
    private ToggleButton star2;
    @FXML
    private ToggleButton star3;
    @FXML
    private ToggleButton star4;
    @FXML
    private ToggleButton star5;
    @FXML
    private TextArea commentTextArea;
    @FXML
    private Button submitButton;
    @FXML
    private Button cancelButton;

    private Event event;
    private int userId;
    private ReviewService reviewService;
    private Stage dialogStage;

    /**
     * Static method to show the rating dialog
     */
    public static void showRatingDialog(Event event, int userId, ReviewService reviewService, Stage parentStage)
            throws Exception {
        FXMLLoader loader = new FXMLLoader(
                RatingDialogController.class.getResource("/com/example/view/RatingDialog.fxml"));
        Parent root = loader.load();

        RatingDialogController controller = loader.getController();
        controller.setEvent(event);
        controller.setUserId(userId);
        controller.setReviewService(reviewService);

        Stage dialogStage = new Stage();
        dialogStage.setTitle("Rate Event");
        dialogStage.initModality(Modality.WINDOW_MODAL);
        dialogStage.initOwner(parentStage);
        dialogStage.setScene(new Scene(root));
        dialogStage.setResizable(false);

        controller.setDialogStage(dialogStage);
        dialogStage.showAndWait();
    }

    public void setEvent(Event event) {
        this.event = event;
        if (eventNameLabel != null) {
            eventNameLabel.setText("Rate Event: " + event.getTitle());
        }
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setReviewService(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    @FXML
    private void initialize() {
        // Utwórz ToggleGroup jeśli nie jest ustawiony przez FXML
        if (ratingGroup == null) {
            ratingGroup = new ToggleGroup();
        }
        star1.setToggleGroup(ratingGroup);
        star2.setToggleGroup(ratingGroup);
        star3.setToggleGroup(ratingGroup);
        star4.setToggleGroup(ratingGroup);
        star5.setToggleGroup(ratingGroup);

        // Setup rating buttons
        star1.setUserData(1);
        star2.setUserData(2);
        star3.setUserData(3);
        star4.setUserData(4);
        star5.setUserData(5);

        // Add listener to update star display
        ratingGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            updateStarDisplay();
        });

        // Check if user has already reviewed this event
        if (reviewService != null && event != null && userId > 0) {
            if (reviewService.hasUserReviewed(event.getId(), userId)) {
                // Load existing review
                loadExistingReview();
            }
        }
    }

    private void loadExistingReview() {
        // For simplicity, we'll allow users to update their review
        // In a more complex implementation, you might want to show the existing review
        submitButton.setText("Update Review");
    }

    private void updateStarDisplay() {
        if (ratingGroup.getSelectedToggle() != null) {
            int selectedRating = (Integer) ratingGroup.getSelectedToggle().getUserData();

            // Update star appearance
            star1.setStyle(selectedRating >= 1 ? "-fx-background-color: #FFD700;" : "");
            star2.setStyle(selectedRating >= 2 ? "-fx-background-color: #FFD700;" : "");
            star3.setStyle(selectedRating >= 3 ? "-fx-background-color: #FFD700;" : "");
            star4.setStyle(selectedRating >= 4 ? "-fx-background-color: #FFD700;" : "");
            star5.setStyle(selectedRating >= 5 ? "-fx-background-color: #FFD700;" : "");
        }
    }

    @FXML
    private void handleSubmit() {
        if (ratingGroup.getSelectedToggle() == null) {
            showAlert("Error", "Please select a rating");
            return;
        }

        int rating = (Integer) ratingGroup.getSelectedToggle().getUserData();
        String comment = commentTextArea.getText().trim();

        try {
            // Check if user already has a review for this event
            if (reviewService.hasUserReviewed(event.getId(), userId)) {
                // Update existing review would require getting the review ID first
                showAlert("Info",
                        "You have already reviewed this event. Creating new review functionality needs review ID to update.");
            } else {
                // Create new review
                Review newReview = reviewService.createReview(event.getId(), userId, rating, comment);
                if (newReview != null) {
                    showAlert("Success", "Thank you for your review!");
                    dialogStage.close();
                } else {
                    showAlert("Error", "Failed to submit review. Please try again.");
                }
            }
        } catch (Exception e) {
            showAlert("Error", "An error occurred: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
