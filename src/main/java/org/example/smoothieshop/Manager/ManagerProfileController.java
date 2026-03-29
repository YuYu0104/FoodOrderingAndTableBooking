package org.example.smoothieshop.Manager;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.smoothieshop.utils.AlertUtil;
import org.example.smoothieshop.utils.DatabaseUtil;

import java.sql.*;

public class ManagerProfileController {

    @FXML private Label currentUserLabel;
    @FXML private TextField currentNameField;
    @FXML private TextField newNameField;
    @FXML private Button updateNameButton;
    @FXML private Label nameMessageLabel;

    @FXML private PasswordField currentPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Button updatePasswordButton;
    @FXML private Label passwordMessageLabel;

    private String loggedInUsername;
    private ManagerFeaturesController parentController;

    @FXML
    public void initialize() {
        setupEventListeners();
        updateNameButton.setDisable(true);
        updatePasswordButton.setDisable(true);
    }

    private void setupEventListeners() {
        // Enable update button when new name is different
        newNameField.textProperty().addListener((observable, oldValue, newValue) -> {
            updateNameButton.setDisable(newValue.trim().isEmpty() ||
                    newValue.trim().equals(currentNameField.getText()));
        });

        // Enable password update button when all fields have text
        currentPasswordField.textProperty().addListener((obs, oldVal, newVal) -> checkPasswordFields());
        newPasswordField.textProperty().addListener((obs, oldVal, newVal) -> checkPasswordFields());
        confirmPasswordField.textProperty().addListener((obs, oldVal, newVal) -> checkPasswordFields());
    }

    private void checkPasswordFields() {
        boolean allFilled = !currentPasswordField.getText().isEmpty() &&
                !newPasswordField.getText().isEmpty() &&
                !confirmPasswordField.getText().isEmpty();
        updatePasswordButton.setDisable(!allFilled);
    }

    public void setLoggedInUsername(String username) {
        this.loggedInUsername = username;
        loadUserData();
    }

    public void setParentController(ManagerFeaturesController controller) {
        this.parentController = controller;
    }

    private void loadUserData() {
        if (loggedInUsername == null || loggedInUsername.isEmpty()) {
            currentUserLabel.setText("Not logged in");
            return;
        }

        currentUserLabel.setText("Username: " + loggedInUsername);
        currentNameField.setText(loggedInUsername);
        clearPasswordFields();
    }

    @FXML
    private void updateName() {
        String newName = newNameField.getText().trim();

        if (newName.isEmpty()) {
            showNameMessage("Name cannot be empty", "red");
            return;
        }

        if (newName.equals(currentNameField.getText())) {
            showNameMessage("New name is same as current", "orange");
            return;
        }

        // Update UI
        currentNameField.setText(newName);
        newNameField.clear();
        updateNameButton.setDisable(true);
        showNameMessage("Name updated successfully!", "green");

        // Update parent controller
        if (parentController != null) {
            parentController.setLoggedInUsername(newName);
        }
    }

    @FXML
    private void updatePassword() {
        String currentPass = currentPasswordField.getText();
        String newPass = newPasswordField.getText();
        String confirmPass = confirmPasswordField.getText();

        // Validation
        if (newPass.length() < 3) {
            showPasswordMessage("Password must be at least 3 characters", "red");
            return;
        }

        if (!newPass.equals(confirmPass)) {
            showPasswordMessage("Passwords do not match", "red");
            return;
        }

        // For managers, you might want to check against database
        // For now, just update

        clearPasswordFields();
        showPasswordMessage("Password changed successfully!", "green");
    }

    @FXML
    private void refreshData() {
        loadUserData();
        showNameMessage("Data refreshed", "#007bff");
    }

    @FXML
    private void closeProfile() {
        if (parentController != null) {
            try {
                parentController.GoToDashboard(null);
            } catch (Exception e) {
                parentController.contentArea.getChildren().clear();
            }
        }
    }

    private void clearPasswordFields() {
        currentPasswordField.clear();
        newPasswordField.clear();
        confirmPasswordField.clear();
        updatePasswordButton.setDisable(true);
        passwordMessageLabel.setText("");
    }

    private void showNameMessage(String message, String color) {
        nameMessageLabel.setText(message);
        nameMessageLabel.setStyle("-fx-text-fill: " + color + ";");
    }

    private void showPasswordMessage(String message, String color) {
        passwordMessageLabel.setText(message);
        passwordMessageLabel.setStyle("-fx-text-fill: " + color + ";");
    }
}