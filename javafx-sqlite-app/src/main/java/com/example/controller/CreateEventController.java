package com.example.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;

import com.example.DatabaseManager;
import com.example.model.Event;
import com.jfoenix.controls.JFXButton;

/**
 * Controller for the event creation screen.
 * This class is part of Michał's module for event creation.
 */
public class CreateEventController extends BaseController {
    
    @FXML private TextField titleField;
    @FXML private TextArea descriptionArea;
    @FXML private ComboBox<String> sportTypeComboBox;
    @FXML private ComboBox<String> skillLevelComboBox;
    @FXML private TextField locationField;
    @FXML private DatePicker datePicker;
    @FXML private Spinner<Integer> hourSpinner;
    @FXML private Spinner<Integer> minuteSpinner;
    @FXML private Slider priceSlider;
    @FXML private Label priceLabel;
    @FXML private Spinner<Integer> maxParticipantsSpinner;
    @FXML private JFXButton createButton;
    @FXML private JFXButton cancelButton;
    @FXML private Label errorLabel;
    
    // Callback for event creation
    private EventCreationCallback callback;
    
    // Current user ID
    private int currentUserId;
    
    /**
     * Interface for event creation callback
     */
    public interface EventCreationCallback {
        void onEventCreated(Event event);
        void onCancel();
    }
    
    /**
     * JavaFX calls this method after FXML fields are injected.
     */
    @FXML
    public void initialize() {
        errorLabel.setVisible(false);

        // Setup sport types
        sportTypeComboBox.getItems().addAll(
            "Football", "Basketball", "Tennis", "Running",
            "Cycling", "Swimming", "Volleyball", "Yoga", "Other"
        );

        // Setup skill levels
        skillLevelComboBox.getItems().addAll(
            "Beginner", "Intermediate", "Advanced", "Professional", "All Levels"
        );

        // Setup time spinners
        hourSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 23, 18));
        minuteSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 59, 0, 5));

        // Setup max participants spinner
        maxParticipantsSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 10));

        // Setup price slider
        priceSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            priceLabel.setText(String.format("Price: $%.2f", newVal.doubleValue()));
        });

        // Default to today's date
        datePicker.setValue(LocalDate.now());

        // Add event listeners
        createButton.setOnAction(this::handleCreateEvent);
        cancelButton.setOnAction(this::handleCancel);
    }
    
    /**
     * Set the callback for event creation.
     */
    public void setCallback(EventCreationCallback callback) {
        this.callback = callback;
    }

    /**
     * Set the current user ID for event creation.
     */
    public void setCurrentUserId(int userId) {
        this.currentUserId = userId;
    }

    /**
     * Handle create event button click
     */
    private void handleCreateEvent(ActionEvent actionEvent) {
        // Validate input
        if (!validateInput()) {
            return;
        }
        
        try {
            // Get values from form
            String title = titleField.getText().trim();
            String description = descriptionArea.getText().trim();
            String sportType = sportTypeComboBox.getValue();
            String skillLevel = skillLevelComboBox.getValue();
            String locationName = locationField.getText().trim();
            
            // Create date-time from date picker and time spinners
            LocalDate date = datePicker.getValue();
            LocalTime time = LocalTime.of(
                hourSpinner.getValue(), 
                minuteSpinner.getValue()
            );
            LocalDateTime eventDateTime = LocalDateTime.of(date, time);
            
            double price = priceSlider.getValue();
            int maxParticipants = maxParticipantsSpinner.getValue();
            
            // TODO: Implement geocoding to get coordinates from location
            // This will be implemented by Michał with help from Dominik's map module
            double latitude = 0.0;
            double longitude = 0.0;
            
            // Create the event using EventService
            com.example.service.EventService eventService = new com.example.service.EventService();
            Event newEvent = eventService.createEvent(
                title,
                description,
                sportType,
                skillLevel,
                currentUserId,
                locationName,
                latitude,
                longitude,
                eventDateTime,
                price,
                maxParticipants
            );
            if (newEvent == null) {
                showError("Failed to create event. Please try again.");
                return;
            }
            // Notify the application about event creation
            if (callback != null) {
                callback.onEventCreated(newEvent);
            }
            
        } catch (Exception e) {
            showError("Error creating event: " + e.getMessage());
        }
    }
    
    /**
     * Handle cancel button click
     */
    private void handleCancel(ActionEvent event) {
        if (callback != null) {
            callback.onCancel();
        }
    }
    
    /**
     * Validate form input
     */
    private boolean validateInput() {
        if (titleField.getText().trim().isEmpty()) {
            showError("Event title is required");
            return false;
        }
        
        if (sportTypeComboBox.getValue() == null) {
            showError("Sport type is required");
            return false;
        }
        
        if (locationField.getText().trim().isEmpty()) {
            showError("Location is required");
            return false;
        }
        
        if (datePicker.getValue() == null) {
            showError("Date is required");
            return false;
        }
        
        // Check if date is in the future
        LocalDate selectedDate = datePicker.getValue();
        LocalDate today = LocalDate.now();
        
        if (selectedDate.isBefore(today)) {
            showError("Event date must be in the future");
            return false;
        }
        
        return true;
    }
    
    /**
     * Show error message
     */
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
    
    /**
     * Clear the form
     */
    public void clearForm() {
        titleField.clear();
        descriptionArea.clear();
        sportTypeComboBox.getSelectionModel().clearSelection();
        skillLevelComboBox.getSelectionModel().clearSelection();
        locationField.clear();
        datePicker.setValue(LocalDate.now());
        hourSpinner.getValueFactory().setValue(18);
        minuteSpinner.getValueFactory().setValue(0);
        priceSlider.setValue(0);
        maxParticipantsSpinner.getValueFactory().setValue(10);
        errorLabel.setVisible(false);
    }
}
