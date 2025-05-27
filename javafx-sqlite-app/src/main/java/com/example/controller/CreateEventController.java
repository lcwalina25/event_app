package com.example.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.net.URL;


import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.util.StringConverter;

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
    @FXML private JFXButton pickOnMapButton;

    // Callback for event creation
    private EventCreationCallback callback;

    // Current user ID
    private int currentUserId;

    private double selectedLatitude = 0.0;
    private double selectedLongitude = 0.0;

    // Add EventService instance
    private com.example.service.EventService eventService;

    // Setter for EventService
    public void setEventService(com.example.service.EventService eventService) {
        this.eventService = eventService;
    }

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
        sportTypeComboBox.getItems().addAll(com.example.util.SportTypeUtil.getSportTypes());

        // Setup skill levels
        skillLevelComboBox.getItems().addAll(
            "Beginner", "Intermediate", "Advanced", "Professional", "All Levels"
        );

        // Setup time spinners
        hourSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 23, 18));
        minuteSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 59, 0, 5));
        
        // Format minutes to always show two digits (01, 02, etc.)
        StringConverter<Integer> minuteConverter = new StringConverter<Integer>() {
            @Override
            public String toString(Integer value) {
                return String.format("%02d", value);
            }
            
            @Override
            public Integer fromString(String string) {
                try {
                    return Integer.parseInt(string);
                } catch (NumberFormatException e) {
                    return 0;
                }
            }
        };
        
        // Apply the converter to the minute spinner
        minuteSpinner.getValueFactory().setConverter(minuteConverter);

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
        pickOnMapButton.setOnAction(e -> openMapDialog());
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
            double latitude = selectedLatitude;
            double longitude = selectedLongitude;

            // Use the injected EventService instance
            Event newEvent = this.eventService.createEvent(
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

        if (locationField.getText().trim().isEmpty() || selectedLatitude == 0.0 || selectedLongitude == 0.0) {
            showError("Location must be selected from the map");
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

    /**
     * Opens a dialog with a map for picking location
     */
    private void openMapDialog() {
        Stage mapStage = new Stage();
        mapStage.initModality(Modality.APPLICATION_MODAL);
        mapStage.setTitle("Choose location on map");
        mapStage.setWidth(800);
        mapStage.setHeight(600);

        WebView webView = new WebView();
        WebEngine webEngine = webView.getEngine();

        try {
            // Use main_map.html instead of google_map.html
            URL mapUrl = getClass().getResource("/main_map.html");
            if (mapUrl == null) {
                throw new Exception("Map resource not found");
            }

            webEngine.load(mapUrl.toExternalForm());

            // Add JavaBridge after page load
            webEngine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
                if (newState == javafx.concurrent.Worker.State.SUCCEEDED) {
                    try {
                        // Add JavaBridge
                        netscape.javascript.JSObject window = (netscape.javascript.JSObject) webEngine.executeScript("window");
                        window.setMember("java", new Object() {
                            // New method with location name support
                            public void onLocationSelected(double lat, double lng, String locationName) {
                                System.out.println("Selected location: " + locationName);
                                System.out.println("Coordinates: " + lat + ", " + lng);
                                selectedLatitude = lat;
                                selectedLongitude = lng;

                                // Set location name in the text field and close the window
                                javafx.application.Platform.runLater(() -> {
                                    locationField.setText(locationName);
                                    mapStage.close();
                                });
                            }

                        });

                        // Set map to selection mode and initialize with Warsaw coordinates from MapService
                        webEngine.executeScript("setSelectionMode();");

                        // First ensure map is initialized
                        webEngine.executeScript("if(!map) initMap();");

                        // Then set the view with the correct coordinates from MapService constants
                        webEngine.executeScript(
                            "map.setView([" + com.example.service.MapService.DEFAULT_LATITUDE + ", " +
                            com.example.service.MapService.DEFAULT_LONGITUDE + "], " +
                            com.example.service.MapService.DEFAULT_ZOOM_LEVEL + ");"
                        );

                    } catch (Exception e) {
                        System.err.println("JavaBridge error: " + e.getMessage());
                        e.printStackTrace();
                    }
                }
            });

            // Add "Use selected coordinates" button below the map
            Button confirmButton = new Button("Use selected coordinates");
            confirmButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-padding: 10px 20px;");
            confirmButton.setOnAction(e -> {
                // Try to get coordinates from localStorage if JavaBridge failed
                try {
                    String latStr = (String) webEngine.executeScript("localStorage.getItem('selectedLatitude')");
                    String lngStr = (String) webEngine.executeScript("localStorage.getItem('selectedLongitude')");
                    String locationName = (String) webEngine.executeScript("localStorage.getItem('selectedLocationName')");

                    if (latStr != null && lngStr != null) {
                        selectedLatitude = Double.parseDouble(latStr);
                        selectedLongitude = Double.parseDouble(lngStr);

                        if (locationName != null && !locationName.isEmpty()) {
                            locationField.setText(locationName);
                        } else {
                            locationField.setText(String.format("Lat: %.6f, Lng: %.6f", selectedLatitude, selectedLongitude));
                        }
                    }
                } catch (Exception ex) {
                    System.err.println("Failed to get coordinates from localStorage: " + ex.getMessage());
                }

                mapStage.close();
            });

            VBox vbox = new VBox(10);
            vbox.getChildren().addAll(webView, confirmButton);
            vbox.setAlignment(javafx.geometry.Pos.CENTER);
            webView.setPrefHeight(550);  // Give more space for the map

            Scene scene = new Scene(vbox, 800, 600);
            mapStage.setScene(scene);
            mapStage.showAndWait();
        } catch (Exception ex) {
            System.err.println("Map loading error: " + ex.getMessage());
            ex.printStackTrace();
            errorLabel.setText("Failed to load map: " + ex.getMessage());
            errorLabel.setVisible(true);
        }
    }
}
