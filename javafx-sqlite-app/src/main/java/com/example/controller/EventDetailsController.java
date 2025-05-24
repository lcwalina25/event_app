package com.example.controller;

import com.example.model.Event;
import javafx.fxml.FXML;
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
    
    private Event event;
    
    public void setEvent(Event event) {
        this.event = event;
        updateUI();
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
        }
    }
    
    @FXML
    private void closeDialog() {
        Stage stage = (Stage) eventNameLabel.getScene().getWindow();
        stage.close();
    }
}
