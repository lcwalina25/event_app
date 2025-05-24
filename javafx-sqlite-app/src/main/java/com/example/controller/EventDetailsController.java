package com.example.controller;

import com.example.model.Event;
import com.example.model.User;
import com.example.service.EventService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import java.time.format.DateTimeFormatter;

/**
 * Controller for the event details view.
 */
public class EventDetailsController {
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
    private Label participantStatusLabel;
    
    @FXML
    private Button joinButton;
    
    @FXML
    private Button leaveButton;
    
    private Event event;
    private EventService eventService;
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
    
    public void setCurrentUserId(int currentUserId) {
        this.currentUserId = currentUserId;
        updateUIIfReady();
    }
    
    private void updateUIIfReady() {
        // Only update UI if we have all the necessary data
        if (event != null && eventService != null && currentUserId > 0) {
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
        } else if (isParticipant) {
            participantStatusLabel.setText("You are participating in this event");
            joinButton.setVisible(false);
            leaveButton.setVisible(true);
        } else {
            if (event.hasSpace()) {
                participantStatusLabel.setText("Would you like to join this event?");
                joinButton.setVisible(true);
                leaveButton.setVisible(false);
            } else {
                participantStatusLabel.setText("This event is full");
                joinButton.setVisible(false);
                leaveButton.setVisible(false);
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
    private void closeDialog() {
        Stage stage = (Stage) eventNameLabel.getScene().getWindow();
        stage.close();
    }
    
    @FXML
    private void initialize() {
        // Make sure buttons are initially hidden until we know the participation status
        joinButton.setVisible(false);
        leaveButton.setVisible(false);
    }
}
