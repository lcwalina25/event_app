package com.example.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Hyperlink;
import javafx.scene.layout.VBox;

import com.example.DatabaseManager;
import com.example.model.User;
import com.jfoenix.controls.JFXButton;

/**
 * Controller for the login screen.
 * This class is part of Mateusz's module for user authentication.
 */
public class LoginController extends BaseController {
    
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private JFXButton loginButton;
    @FXML private Hyperlink registerLink;
    @FXML private Label errorLabel;
    @FXML private VBox loginFormContainer;
    
    // Authentication callback interface
    private AuthenticationCallback authCallback;
    
    /**
     * Interface for authentication result callback
     */
    public interface AuthenticationCallback {
        void onLoginSuccess(User user);
        void onLoginFailure(String errorMessage);
    }
    
    /**
     * Constructor
     */
    public LoginController(DatabaseManager dbManager, AuthenticationCallback callback) {
        super(dbManager);
        this.authCallback = callback;
    }
    
    @Override
    public void initialize() {
        // Initialize UI components
        errorLabel.setVisible(false);
        
        // Add event listeners
        loginButton.setOnAction(this::handleLogin);
        registerLink.setOnAction(this::showRegistrationForm);
    }
    
    /**
     * Handle login button click
     */
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        
        // Validate input
        if (username.isEmpty() || password.isEmpty()) {
            showError("Username and password are required");
            return;
        }
        
        // Attempt login
        // TODO: Implement actual authentication logic in UserService
        // This will be implemented by Mateusz
        
        // For template purposes, simulate successful login
        User user = new User(1, username, username + "@example.com", "Test User");
        
        if (user != null) {
            errorLabel.setVisible(false);
            
            // Notify the application about successful login
            if (authCallback != null) {
                authCallback.onLoginSuccess(user);
            }
        } else {
            showError("Invalid username or password");
            
            // Notify about login failure
            if (authCallback != null) {
                authCallback.onLoginFailure("Authentication failed");
            }
        }
    }
    
    /**
     * Show registration form
     */
    private void showRegistrationForm(ActionEvent event) {
        // TODO: Implement navigation to registration screen
        // This will be implemented by Mateusz
        
        System.out.println("Registration link clicked - to be implemented");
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
        usernameField.clear();
        passwordField.clear();
        errorLabel.setVisible(false);
    }
}
