package com.example.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import com.example.DatabaseManager;
import com.example.model.User;
import com.jfoenix.controls.JFXButton;


/**
 * Controller for the profile editor screen.
 * Allows users to edit their profile information including username, email, full name, and password.
 */
public class ProfileEditorController extends BaseController {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private TextField fullNameField;
    @FXML private PasswordField currentPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private JFXButton saveButton;
    @FXML private JFXButton cancelButton;
    @FXML private Label errorLabel;

    private User currentUser;

    private ProfileUpdateCallback updateCallback;

    /**
     * Callback interface for profile update events
     */
    public interface ProfileUpdateCallback {
        void onProfileUpdated(User updatedUser);
        void onCancel();
    }

    /**
     * Constructor for ProfileEditorController
     *
     * @param dbManager DatabaseManager instance
     * @param currentUser Current user object
     * @param updateCallback Callback for profile update events
     */
    public ProfileEditorController(DatabaseManager dbManager, User currentUser, ProfileUpdateCallback updateCallback) {
        super(dbManager);
        this.currentUser = currentUser;
        this.updateCallback = updateCallback;
    }


    @Override
    public void initialize() {

        if(currentUser != null) {
            usernameField.setText(currentUser.getUsername());
            emailField.setText(currentUser.getEmail());
            fullNameField.setText(currentUser.getFullName());
        }

        errorLabel.setVisible(false);
        saveButton.setOnAction(this::handleSave);
        cancelButton.setOnAction(e -> {
            if (updateCallback != null) {
                updateCallback.onCancel();
            }
        });
    }

    /**
     * Handle the save button action
     *
     * @param event ActionEvent triggered by the save button
     */
    private void handleSave(ActionEvent event) {
    if(fullNameField == null || emailField == null ||
        fullNameField.getText() == null || emailField.getText() == null ||
        fullNameField.getText().isEmpty() || emailField.getText().isEmpty()) {
        errorLabel.setText("Please fill in all fields.");
        errorLabel.setVisible(true);
        return;
    }

        if(!newPasswordField.getText().equals(confirmPasswordField.getText())) {
            errorLabel.setText("New passwords do not match.");
            errorLabel.setVisible(true);
            return;
        }

        try{
            boolean success = false;

            if(!newPasswordField.getText().isEmpty()) {
                success = userService.changePassword(currentUser.getId(), currentPasswordField.getText(), newPasswordField.getText());
                if(!success) {
                    errorLabel.setText("Failed to update password.");
                    errorLabel.setVisible(true);
                    return;
                }
            }
            success = userService.updateUserProfile(currentUser.getId(), emailField.getText(), fullNameField.getText());
            if(success) {
                currentUser.setFullName(fullNameField.getText().trim());
                currentUser.setEmail(emailField.getText().trim());
                if (updateCallback != null) {
                    updateCallback.onProfileUpdated(currentUser);
                }
            } else {
                errorLabel.setText("Failed to update profile.");
                errorLabel.setVisible(true);
            }
        } catch (Exception e) {
            errorLabel.setText("An error occurred: " + e.getMessage());
            errorLabel.setVisible(true);
        }
    }
}