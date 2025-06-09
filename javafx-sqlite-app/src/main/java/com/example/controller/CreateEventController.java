package com.example.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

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
import javafx.scene.layout.Priority;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.util.StringConverter;

import com.example.model.Event;
import com.jfoenix.controls.JFXButton;

/**
 * Controller for the event creation screen.
 */
public class CreateEventController extends BaseController {

    @FXML
    private TextField titleField;
    @FXML
    private TextArea descriptionArea;
    @FXML
    private ComboBox<String> sportTypeComboBox;
    @FXML
    private ComboBox<String> skillLevelComboBox;
    @FXML
    private TextField locationField;
    @FXML
    private DatePicker datePicker;
    @FXML
    private Spinner<Integer> hourSpinner;
    @FXML
    private Spinner<Integer> minuteSpinner;
    @FXML
    private Slider priceSlider;
    @FXML
    private Label priceLabel;
    @FXML
    private Spinner<Integer> maxParticipantsSpinner;
    @FXML
    private JFXButton createButton;
    @FXML
    private JFXButton cancelButton;
    @FXML
    private Label errorLabel;
    @FXML
    private JFXButton pickOnMapButton;

    // Callback for event creation
    private EventCreationCallback callback;

    // Current user ID
    private int currentUserId;

    private double selectedLatitude = 0.0;
    private double selectedLongitude = 0.0;

    // Add EventService instance
    private com.example.service.EventService eventService;

    // Temporary fields to store location data from map dialog via Java bridge
    private double tempDialogLatitude;
    private double tempDialogLongitude;
    private String tempDialogLocationName;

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
                "Beginner", "Intermediate", "Advanced", "Professional", "All Levels");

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
                    minuteSpinner.getValue());
            LocalDateTime eventDateTime = LocalDateTime.of(date, time);

            double price = priceSlider.getValue();
            int maxParticipants = maxParticipantsSpinner.getValue();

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
                    maxParticipants);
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
     * Opens a dialog with a map for picking location
     */
    private void openMapDialog() {
        Stage mapStage = new Stage();
        mapStage.initModality(Modality.APPLICATION_MODAL);
        mapStage.setTitle("Pick Location on Map");

        WebView webView = new WebView();
        WebEngine webEngine = webView.getEngine();

        // Enable JavaScript
        webEngine.setJavaScriptEnabled(true); // Expose a Java object to JavaScript with retry mechanism
        webEngine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == javafx.concurrent.Worker.State.SUCCEEDED) {
                try {
                    // Small delay to ensure page is fully loaded
                    Thread.sleep(100);

                    netscape.javascript.JSObject window = (netscape.javascript.JSObject) webEngine
                            .executeScript("window");
                    window.setMember("java", new Object() {
                        // Method called by JavaScript when a location is selected on the map
                        @SuppressWarnings("unused") // Used by JavaScript
                        public void onLocationSelected(double lat, double lng, String locationNameFromJS) {
                            // Store in temporary fields
                            CreateEventController.this.tempDialogLatitude = lat;
                            CreateEventController.this.tempDialogLongitude = lng;
                            CreateEventController.this.tempDialogLocationName = locationNameFromJS;

                            // Update the locationField in the main form for immediate feedback
                            javafx.application.Platform.runLater(() -> {
                                if (locationNameFromJS != null && !locationNameFromJS.isEmpty()) {
                                    locationField.setText(locationNameFromJS);
                                } else {
                                    locationField.setText(String.format("Lat: %.6f, Lng: %.6f", lat, lng));
                                }
                            });
                        }
                    });

                    // Set map to selection mode and initialize with Warsaw coordinates from
                    // MapService
                    webEngine.executeScript("if(!window.map) initMap(); setSelectionMode(); map.setView(["
                            + com.example.service.MapService.DEFAULT_LATITUDE + ", "
                            + com.example.service.MapService.DEFAULT_LONGITUDE + "], "
                            + com.example.service.MapService.DEFAULT_ZOOM_LEVEL + ");");

                } catch (Exception e) {
                    System.err.println("Error setting up JavaBridge: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });

        // Load the map HTML
        try {
            String mapHtmlUrl = getClass().getResource("/main_map.html").toExternalForm();
            webEngine.load(mapHtmlUrl);
        } catch (Exception e) {
            e.printStackTrace();
            // Use the showError method from BaseController (assuming it takes title and
            // message)
            super.showErrorMessage("Map Error", "Could not load map: " + e.getMessage());
            return;
        }

        // Create the location button after HTML is loaded
        Button confirmButton = new Button("Use selected coordinates");
        confirmButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-padding: 10px 20px;");
        confirmButton.setOnAction(e -> {
            // Try to get coordinates from localStorage if JavaBridge failed
            try {
                String latStr = (String) webEngine.executeScript("localStorage.getItem('selectedLatitude')");
                String lngStr = (String) webEngine.executeScript("localStorage.getItem('selectedLongitude')");
                String locationName = (String) webEngine.executeScript("localStorage.getItem('selectedLocationName')");

                System.out.println("Debug - localStorage values:");
                System.out.println("Lat: " + latStr);
                System.out.println("Lng: " + lngStr);
                System.out.println("Name: " + locationName);

                if (latStr != null && !latStr.equals("null") && lngStr != null && !lngStr.equals("null")) {
                    this.tempDialogLatitude = Double.parseDouble(latStr);
                    this.tempDialogLongitude = Double.parseDouble(lngStr);
                    if (locationName != null && !locationName.equals("null")) {
                        this.tempDialogLocationName = locationName;
                    }
                }
            } catch (Exception ex) {
                System.err.println("Failed to retrieve location from localStorage: " + ex.getMessage());
                ex.printStackTrace();
            }

            // Try to get coordinates directly from JavaScript variables if localStorage
            // failed
            if (this.tempDialogLatitude == 0.0 && this.tempDialogLongitude == 0.0) {
                try {
                    Object jsLat = webEngine.executeScript("selectedLatitude");
                    Object jsLng = webEngine.executeScript("selectedLongitude");
                    Object jsName = webEngine.executeScript("selectedLocationName");

                    System.out.println("Debug - JavaScript variables:");
                    System.out.println("JS Lat: " + jsLat);
                    System.out.println("JS Lng: " + jsLng);
                    System.out.println("JS Name: " + jsName);

                    if (jsLat != null && jsLng != null) {
                        double lat = Double.parseDouble(jsLat.toString());
                        double lng = Double.parseDouble(jsLng.toString());
                        if (lat != 0.0 || lng != 0.0) {
                            this.tempDialogLatitude = lat;
                            this.tempDialogLongitude = lng;
                            if (jsName != null && !jsName.toString().isEmpty() && !jsName.toString().equals("null")) {
                                this.tempDialogLocationName = jsName.toString();
                            }
                        }
                    }
                } catch (Exception jsEx) {
                    System.err.println("Failed to retrieve location from JavaScript variables: " + jsEx.getMessage());
                }
            }

            // Use the data received via the Java bridge and stored in temp fields
            this.selectedLatitude = this.tempDialogLatitude;
            this.selectedLongitude = this.tempDialogLongitude;

            System.out.println("Final coordinates: Lat=" + this.selectedLatitude + ", Lng=" + this.selectedLongitude);

            // Set the locationField text based on what was received
            if (this.tempDialogLocationName != null && !this.tempDialogLocationName.isEmpty()
                    && !this.tempDialogLocationName.equals("null")) {
                locationField.setText(this.tempDialogLocationName);
            } else if (this.selectedLatitude != 0.0 || this.selectedLongitude != 0.0) { // Basic check for valid coords
                locationField
                        .setText(String.format("Lat: %.6f, Lng: %.6f", this.selectedLatitude, this.selectedLongitude));
            } else {
                locationField.setText(""); // Clear if no valid location was selected
                System.err.println("CreateEventController: No valid location data from map dialog.");

                // Show error to user
                super.showErrorMessage("Location Error",
                        "Please select a location on the map first by clicking on it.");
                return; // Don't close the dialog
            }
            mapStage.close();
        });

        // Ensure the button is added to a layout and the stage is shown
        VBox layout = new VBox(10, webView, confirmButton);
        layout.setPadding(new Insets(10));
        VBox.setVgrow(webView, Priority.ALWAYS);
        confirmButton.setMaxWidth(Double.MAX_VALUE);

        Scene scene = new Scene(layout, 600, 500);
        mapStage.setScene(scene);
        mapStage.showAndWait();
    }

    @FXML
    private void handleSaveEvent() {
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
                    minuteSpinner.getValue());
            LocalDateTime eventDateTime = LocalDateTime.of(date, time);

            double price = priceSlider.getValue();
            int maxParticipants = maxParticipantsSpinner.getValue();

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
                    maxParticipants);
            if (newEvent == null) {
                // Use showError from BaseController
                super.showErrorMessage("Error", "Failed to create event. Please try again.");
                return;
            }
            // Notify the application about event creation
            if (callback != null) {
                callback.onEventCreated(newEvent);
            }

        } catch (Exception e) {
            // Use showError from BaseController for consistency
            super.showErrorMessage("Error", "Error creating event: " + e.getMessage());
        }
    }
}
