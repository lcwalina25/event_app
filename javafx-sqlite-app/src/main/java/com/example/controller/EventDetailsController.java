package com.example.controller;

import com.example.model.Event;
import com.example.model.User;
import com.example.service.EventService;
import com.example.service.ReviewService;
import com.example.service.UserService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.time.format.DateTimeFormatter;

/**
 * Controller for the event details view.
 */
public class EventDetailsController {
    /**
     * Interface for event deletion callback
     */
    public interface EventDeletionCallback {
        void onEventDeleted(int eventId);
    }

    private EventDeletionCallback deletionCallback;

    /**
     * Sets the callback to be invoked after event deletion.
     * @param callback callback object
     */
    public void setDeletionCallback(EventDeletionCallback callback) {
        this.deletionCallback = callback;
    }

    @FXML
    private Label eventNameLabel;

    @FXML
    private Label eventDateLabel;

    @FXML
    private Label eventLocationLabel;

    @FXML
    private Label eventDescriptionLabel;

    @FXML
    private Label participantsLabel;

    @FXML
    private VBox participantsListBox;

    @FXML
    private Label ownerNameLabel;

    @FXML
    private Label participantStatusLabel;

    @FXML
    private Label sportTypeLabel;

    @FXML
    private Label priceLabel;

    @FXML
    private Button participationButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Button rateOrganizerButton;
    private Event event;
    private EventService eventService;
    private UserService userService;
    private ReviewService reviewService;
    private int currentUserId;
    private boolean isParticipant = false;
    private boolean isCreator = false;

    /**
     * Sets the event to be displayed in the details view.
     * @param event event to display
     */
    public void setEvent(Event event) {
        this.event = event;
        updateUIIfReady();
    }

    /**
     * Sets the event service.
     * @param eventService event service
     */
    public void setEventService(EventService eventService) {
        this.eventService = eventService;
        updateUIIfReady();
    }

    /**
     * Sets the user service.
     * @param userService user service
     */
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    /**
     * Sets the review service.
     * @param reviewService review service
     */
    public void setReviewService(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    /**
     * Sets the current user ID.
     * @param currentUserId user identifier
     */
    public void setCurrentUserId(int currentUserId) {
        this.currentUserId = currentUserId;
        updateUIIfReady();
    }

    /**
     * Updates the UI if all required data is available.
     */
    private void updateUIIfReady() {
        // Only update UI if we have all the necessary data
        if (event != null && eventService != null && userService != null && currentUserId > 0) {
            updateUI();
        }
    }

    /**
     * Updates all UI elements based on the event data.
     */
    private void updateUI() {
        if (event != null) {
            eventNameLabel.setText(event.getTitle());

            if (event.getEventDate() != null) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                eventDateLabel.setText("Date: " + event.getEventDate().format(formatter));
            } else {
                eventDateLabel.setText("Date: Not specified");
            }

            eventLocationLabel.setText("Location: " + event.getLocationName());
            eventDescriptionLabel.setText(event.getDescription());

            // Set sport type and price
            if (sportTypeLabel != null) {
                sportTypeLabel.setText(event.getSportType() != null ? event.getSportType() : "N/A");
            }
            if (priceLabel != null) {
                priceLabel.setText(String.format("%.2f zł", event.getPrice()));
            }

            // Update participants information
            int participantCount = event.getParticipantCount();
            int maxParticipants = event.getMaxParticipants();
            String maxStr = (maxParticipants > 0) ? String.valueOf(maxParticipants) : "∞";
            participantsLabel.setText(participantCount + "/" + maxStr + " participant" + (participantCount != 1 ? "s" : ""));
            // Display owner information
            User creator = null;
            // First try to get from event's creator reference
            if (event.getCreator() != null) {
                creator = event.getCreator();
            } else {
                // Then try to find in participants list
                for (User participant : event.getParticipants()) {
                    if (participant.getId() == event.getCreatorId()) {
                        creator = participant;
                        break;
                    }
                }
                // Finally try to fetch from UserService
                if (creator == null && userService != null) {
                    creator = userService.getUserById(event.getCreatorId());
                }
            }

            ownerNameLabel.setText(creator != null ? creator.getUsername() : "Unknown");

            // Update participants list with nicknames
            participantsListBox.getChildren().clear();

            if (event.getParticipants() != null && !event.getParticipants().isEmpty()) {
                for (User participant : event.getParticipants()) {
                    Label participantLabel = new Label(participant.getUsername());
                    if (participant.getId() == event.getCreatorId()) {
                        participantLabel.setText(participant.getUsername() + " (Owner)");
                        participantLabel.setStyle("-fx-font-weight: bold;");
                    }
                    participantsListBox.getChildren().add(participantLabel);
                }
            } else {
                Label noParticipantsLabel = new Label("No participants yet");
                participantsListBox.getChildren().add(noParticipantsLabel);
            }

            // Check if current user is the creator or a participant
            isCreator = event.getCreatorId() == currentUserId;
            isParticipant = checkIfParticipant();

            // Update UI based on participation status
            updateParticipationUI();
        }
    }

    /**
     * Check if the current user is a participant in the event.
     *
     * @return true if the user is a participant, false otherwise
     */
    private boolean checkIfParticipant() {
        if (event.getParticipants() != null) {
            for (User participant : event.getParticipants()) {
                if (participant.getId() == currentUserId) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Update the UI elements based on the user's participation status.
     */
    private void updateParticipationUI() {
        if (isCreator) {
            participantStatusLabel.setText("You are the creator of this event");
            participationButton.setVisible(false);
            deleteButton.setVisible(true);
            rateOrganizerButton.setVisible(false); // Creator can't rate themselves
        } else if (isParticipant) {
            participantStatusLabel.setText("You are participating in this event");
            participationButton.setVisible(true);
            participationButton.setText("Leave");
            participationButton.setStyle("-fx-background-color: #FF5722; -fx-text-fill: white;");
            deleteButton.setVisible(false);
            rateOrganizerButton.setVisible(true); // Participants can rate organizer
        } else {
            if (event.hasSpace()) {
                participantStatusLabel.setText("Would you like to join this event?");
                participationButton.setVisible(true);
                participationButton.setText("Join");
                participationButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
                deleteButton.setVisible(false);
                rateOrganizerButton.setVisible(false); // Non-participants can't rate
            } else {
                participantStatusLabel.setText("This event is full");
                participationButton.setVisible(false);
                deleteButton.setVisible(false);
                rateOrganizerButton.setVisible(false);
            }
        }
    }

    /**
     * Toggle participation status for the current user in the event.
     * If the user is a participant, they will be removed; otherwise, they will be added if space is available.
     */
    @FXML
    private void toggleParticipation() {
        if (eventService != null && event != null) {
            boolean success = false;
            if (isParticipant) {
                success = eventService.removeParticipant(event.getId(), currentUserId);
            } else if (event.hasSpace()) {
                success = eventService.addParticipant(event.getId(), currentUserId);
            }
            if (success) {
                Event updatedEvent = eventService.getEventById(event.getId());
                setEvent(updatedEvent);
            }
        }
    }

    /**
     * Delete the event if the user is the creator.
     * Shows a confirmation dialog before deletion.
     */
    @FXML
    private void deleteEvent() {
        if (eventService != null && event != null) {
            // Show confirmation dialog
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Delete Event");
            alert.setHeaderText("Are you sure?");
            alert.setContentText("This will permanently delete the event and cannot be undone.");

            alert.showAndWait().ifPresent(response -> {
                if (response == javafx.scene.control.ButtonType.OK) {
                    boolean success = eventService.deleteEvent(event.getId(), currentUserId);
                    if (success) {
                        // Notify deletion callback
                        if (deletionCallback != null) {
                            deletionCallback.onEventDeleted(event.getId());
                        }
                        // Close the dialog after successful deletion
                        closeDialog();
                    } else {
                        // Show error if deletion failed
                        Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                        errorAlert.setTitle("Error");
                        errorAlert.setHeaderText(null);
                        errorAlert.setContentText("Could not delete event. Please try again.");
                        errorAlert.showAndWait();
                    }
                }
            });
        }
    }

    /**
     * Close the dialog without any action.
     */
    @FXML
    private void closeDialog() {
        Stage stage = (Stage) eventNameLabel.getScene().getWindow();
        stage.close();
    }

    /**
     * Open the rating dialog for the organizer of the event.
     * This allows participants to rate the organizer after the event.
     */
    @FXML
    private void rateOrganizer() {
        if (event != null && reviewService != null) {
            // Open rating dialog for the organizer
            try {
                RatingDialogController.showRatingDialog(event, currentUserId, reviewService,
                        (Stage) eventNameLabel.getScene().getWindow());
            } catch (Exception e) {
                Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                errorAlert.setTitle("Error");
                errorAlert.setHeaderText(null);
                errorAlert.setContentText("Could not open rating dialog: " + e.getMessage());
                errorAlert.showAndWait();
            }
        }
    }

    /**
     * Initialize the controller.
     * This method is called by JavaFX after the FXML file has been loaded.
     */
    @FXML
    private void initialize() {
        participationButton.setVisible(false);
        deleteButton.setVisible(false);
        rateOrganizerButton.setVisible(false);
    }
}
