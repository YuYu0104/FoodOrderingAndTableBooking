package org.example.smoothieshop.Admin.AdminFeatures;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.smoothieshop.utils.AlertUtil;
import org.example.smoothieshop.utils.DatabaseUtil;

import java.sql.*;

public class ProfileController {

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
    private AdminFeaturesController parentController;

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

    public void setParentController(AdminFeaturesController controller) {
        this.parentController = controller;
    }

    private void loadUserData() {
        if (loggedInUsername == null || loggedInUsername.isEmpty()) {
            currentUserLabel.setText("Not logged in");
            return;
        }

        currentUserLabel.setText("Username: " + loggedInUsername);

        try (Connection conn = DatabaseUtil.getConnection()) {
            // Check if admin table exists
            DatabaseMetaData meta = conn.getMetaData();
            ResultSet tables = meta.getTables(null, null, "admin", null);

            if (tables.next()) {
                // Table exists, try to get data
                String sql = "SELECT username, full_name FROM admin WHERE username = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, loggedInUsername);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    String fullName = rs.getString("full_name");
                    if (fullName != null && !fullName.trim().isEmpty()) {
                        currentNameField.setText(fullName);
                        currentUserLabel.setText("Username: " + loggedInUsername + " (" + fullName + ")");
                    } else {
                        currentNameField.setText(loggedInUsername);
                    }
                } else {
                    // Admin not in database, use default
                    currentNameField.setText(loggedInUsername);
                }
            } else {
                // Table doesn't exist, use default
                currentNameField.setText(loggedInUsername);
            }

        } catch (SQLException e) {
            System.err.println("Error loading user data: " + e.getMessage());
            currentNameField.setText(loggedInUsername);
        }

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

        try (Connection conn = DatabaseUtil.getConnection()) {
            // Check if admin table exists
            DatabaseMetaData meta = conn.getMetaData();
            ResultSet tables = meta.getTables(null, null, "admin", null);

            if (!tables.next()) {
                // Create table if it doesn't exist
                createAdminTable(conn);
                // Insert current user
                insertAdminUser(conn, loggedInUsername, "123", newName);
            } else {
                // Check if user exists in table
                String checkSql = "SELECT id FROM admin WHERE username = ?";
                PreparedStatement checkStmt = conn.prepareStatement(checkSql);
                checkStmt.setString(1, loggedInUsername);
                ResultSet rs = checkStmt.executeQuery();

                if (rs.next()) {
                    // Update existing user
                    String updateSql = "UPDATE admin SET full_name = ? WHERE username = ?";
                    PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                    updateStmt.setString(1, newName);
                    updateStmt.setString(2, loggedInUsername);
                    updateStmt.executeUpdate();
                } else {
                    // Insert new user
                    insertAdminUser(conn, loggedInUsername, "123", newName);
                }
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

        } catch (SQLException e) {
            System.err.println("Update error: " + e.getMessage());
            showNameMessage("Error updating name", "red");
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

        // Verify current password
        if (!verifyCurrentPassword(currentPass)) {
            showPasswordMessage("Current password is incorrect", "red");
            currentPasswordField.clear();
            currentPasswordField.requestFocus();
            return;
        }

        // Update password
        try (Connection conn = DatabaseUtil.getConnection()) {
            // Check if admin table exists
            DatabaseMetaData meta = conn.getMetaData();
            ResultSet tables = meta.getTables(null, null, "admin", null);

            if (!tables.next()) {
                // Create table
                createAdminTable(conn);
            }

            // Check if user exists
            String checkSql = "SELECT id FROM admin WHERE username = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, loggedInUsername);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                // Update password
                String updateSql = "UPDATE admin SET password = ? WHERE username = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setString(1, newPass);
                updateStmt.setString(2, loggedInUsername);
                updateStmt.executeUpdate();
            } else {
                // Insert new user with new password
                String fullName = currentNameField.getText();
                insertAdminUser(conn, loggedInUsername, newPass, fullName);
            }

            clearPasswordFields();
            showPasswordMessage("Password changed successfully!", "green");

        } catch (SQLException e) {
            System.err.println("Password update error: " + e.getMessage());
            showPasswordMessage("Error updating password", "red");
        }
    }

    private boolean verifyCurrentPassword(String inputPassword) {
        // First try database
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT password FROM admin WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, loggedInUsername);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String storedPassword = rs.getString("password");
                return storedPassword != null && storedPassword.equals(inputPassword);
            }
        } catch (SQLException e) {
            System.err.println("Database verification error: " + e.getMessage());
        }

        // Fallback to hardcoded credentials
        return (loggedInUsername.equals("Yu Yu") && inputPassword.equals("123")) ||
                (loggedInUsername.equals("admin") && inputPassword.equals("admin123")) ||
                (loggedInUsername.equals("yuyu") && inputPassword.equals("123"));
    }

    private void createAdminTable(Connection conn) throws SQLException {
        Statement stmt = conn.createStatement();
        String sql = "CREATE TABLE IF NOT EXISTS admin (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "username VARCHAR(50) UNIQUE NOT NULL, " +
                "password VARCHAR(100) NOT NULL, " +
                "full_name VARCHAR(100), " +
                "email VARCHAR(100), " +
                "phone_number VARCHAR(20), " +
                "role VARCHAR(20) DEFAULT 'admin', " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "last_login TIMESTAMP NULL" +
                ")";
        stmt.execute(sql);
    }

    private void insertAdminUser(Connection conn, String username, String password, String fullName) throws SQLException {
        String sql = "INSERT INTO admin (username, password, full_name) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE password = VALUES(password), full_name = VALUES(full_name)";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, username);
        stmt.setString(2, password);
        stmt.setString(3, fullName != null ? fullName : username);
        stmt.executeUpdate();
    }

    private void showNameMessage(String message, String color) {
        nameMessageLabel.setText(message);
        nameMessageLabel.setStyle("-fx-text-fill: " + color + ";");
    }

    private void showPasswordMessage(String message, String color) {
        passwordMessageLabel.setText(message);
        passwordMessageLabel.setStyle("-fx-text-fill: " + color + ";");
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
}