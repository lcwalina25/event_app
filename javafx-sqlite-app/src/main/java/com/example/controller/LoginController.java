package com.example.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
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
    private Runnable showRegisterCallback;
    private com.example.service.UserService userService;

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
    public LoginController(DatabaseManager dbManager, AuthenticationCallback callback, Runnable showRegisterCallback) {
        super(dbManager);
        this.authCallback = callback;
        this.showRegisterCallback = showRegisterCallback;
        this.userService = new com.example.service.UserService(dbManager);
    }

    @Override
    public void initialize() {
        // Initialize UI components
        errorLabel.setVisible(false);

        // Add event listeners
        loginButton.setOnAction(this::handleLogin);
        registerLink.setOnAction(e -> {
            if (showRegisterCallback != null) {
                showRegisterCallback.run();
            }
        });
        usernameField.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                handleLogin(new ActionEvent());
            }
        });

        passwordField.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                handleLogin(new ActionEvent());
            }
        });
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

        // Attempt login using UserService
        User user = userService.login(username, password);

        if (user != null) {
            errorLabel.setVisible(false);
            if (authCallback != null) {
                authCallback.onLoginSuccess(user);
            }
        } else {
            showError("Invalid username or password");
            if (authCallback != null) {
                authCallback.onLoginFailure("Authentication failed");
            }
        }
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
