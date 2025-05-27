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
    
    // Setter for the deletion callback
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
    private Button joinButton;
    @FXML
    private Button leaveButton;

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

    public void setEvent(Event event) {
        this.event = event;
        updateUIIfReady();
    }

    public void setEventService(EventService eventService) {
        this.eventService = eventService;
        updateUIIfReady();
    }

    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    public void setReviewService(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    public void setCurrentUserId(int currentUserId) {
        this.currentUserId = currentUserId;
        updateUIIfReady();
    }

    private void updateUIIfReady() {
        // Only update UI if we have all the necessary data
        if (event != null && eventService != null && userService != null && currentUserId > 0) {
            updateUI();
        }
    }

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

            // Update participants information
            int participantCount = event.getParticipantCount();
            participantsLabel.setText(participantCount + " participant" + (participantCount != 1 ? "s" : ""));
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

    private void updateParticipationUI() {
        if (isCreator) {
            participantStatusLabel.setText("You are the creator of this event");
            joinButton.setVisible(false);
            leaveButton.setVisible(false);
            deleteButton.setVisible(true);
            rateOrganizerButton.setVisible(false); // Creator can't rate themselves
        } else if (isParticipant) {
            participantStatusLabel.setText("You are participating in this event");
            joinButton.setVisible(false);
            leaveButton.setVisible(true);
            deleteButton.setVisible(false);
            rateOrganizerButton.setVisible(true); // Participants can rate organizer
        } else {
            if (event.hasSpace()) {
                participantStatusLabel.setText("Would you like to join this event?");
                joinButton.setVisible(true);
                leaveButton.setVisible(false);
                deleteButton.setVisible(false);
                rateOrganizerButton.setVisible(false); // Non-participants can't rate
            } else {
                participantStatusLabel.setText("This event is full");
                joinButton.setVisible(false);
                leaveButton.setVisible(false);
                deleteButton.setVisible(false);
                rateOrganizerButton.setVisible(false);
            }
        }
    }

    @FXML
    private void joinEvent() {
        if (eventService != null && event != null) {
            boolean success = eventService.addParticipant(event.getId(), currentUserId);
            if (success) {
                // Refresh event data after joining
                Event updatedEvent = eventService.getEventById(event.getId());
                setEvent(updatedEvent);
            }
        }
    }

    @FXML
    private void leaveEvent() {
        if (eventService != null && event != null) {
            boolean success = eventService.removeParticipant(event.getId(), currentUserId);
            if (success) {
                // Refresh event data after leaving
                Event updatedEvent = eventService.getEventById(event.getId());
                setEvent(updatedEvent);
            }
        }
    }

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

    @FXML
    private void closeDialog() {
        Stage stage = (Stage) eventNameLabel.getScene().getWindow();
        stage.close();
    }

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

    @FXML
    private void initialize() {
        // Make sure buttons are initially hidden until we know the participation status
        joinButton.setVisible(false);
        leaveButton.setVisible(false);
        deleteButton.setVisible(false);
        rateOrganizerButton.setVisible(false);
    }
}
