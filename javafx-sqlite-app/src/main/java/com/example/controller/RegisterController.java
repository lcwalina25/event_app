package com.example.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import com.example.DatabaseManager;
import com.example.model.User;
import com.example.service.UserService;
import com.jfoenix.controls.JFXButton;

import java.io.IOException;

public class RegisterController extends BaseController {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private TextField fullNameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private CheckBox termsCheckbox;
    @FXML private JFXButton registerButton;
    @FXML private Hyperlink loginLink;
    @FXML private Label errorLabel;

    private UserService userService;
    private RegistrationCallback registrationCallback;

    /**
     * Callback interface for registration results
     */
    public interface RegistrationCallback {
        void onRegistrationSuccess(User user);
        void onRegistrationFailure(String errorMessage);
    }

    public RegisterController(DatabaseManager dbManager, RegistrationCallback callback) {
        super(dbManager);
        this.registrationCallback = callback;
        this.userService = new UserService(dbManager);
    }

    @Override
    public void initialize() {
        // Initialize UI components
        errorLabel.setVisible(false);

        // Add event listeners
        registerButton.setOnAction(this::handleRegistration);
        loginLink.setOnAction(this::showLoginForm);
    }

    /**
     * Handle registration form submission
     */
    private void handleRegistration(ActionEvent event) {
        // Clear previous errors
        errorLabel.setVisible(false);

        // Get form values
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        // Validate input
        if (username.isEmpty() || email.isEmpty() || fullName.isEmpty() || password.isEmpty()) {
            showError("All fields are required");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showError("Passwords do not match");
            return;
        }

        if (!termsCheckbox.isSelected()) {
            showError("You must agree to the Terms and Conditions");
            return;
        }

        // Validate email format
        if (!email.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            showError("Please enter a valid email address");
            return;
        }

        // Attempt registration
        try {
            User newUser = userService.registerUser(username, password, email, fullName);

            if (newUser != null) {
                // Registration successful
                if (registrationCallback != null) {
                    registrationCallback.onRegistrationSuccess(newUser);
                }
            } else {
                showError("Registration failed. Username or email may already be taken.");
                if (registrationCallback != null) {
                    registrationCallback.onRegistrationFailure("Registration failed");
                }
            }
        } catch (Exception e) {
            showError("Registration error: " + e.getMessage());
            if (registrationCallback != null) {
                registrationCallback.onRegistrationFailure(e.getMessage());
            }
        }
    }

    /**
     * Show login form
     */
    private void showLoginForm(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent loginView = loader.load();

            // Switch to login scene
            Scene scene = registerButton.getScene();
            scene.setRoot(loginView);

        } catch (IOException e) {
            showError("Could not load login form: " + e.getMessage());
        }
    }

    /**
     * Show error message
     */
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}