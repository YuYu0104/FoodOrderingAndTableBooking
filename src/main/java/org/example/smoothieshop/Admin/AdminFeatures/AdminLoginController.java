package org.example.smoothieshop.Admin.AdminFeatures;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.smoothieshop.utils.AlertUtil;
import org.example.smoothieshop.utils.DatabaseUtil;

import java.io.IOException;
import java.sql.*;

public class AdminLoginController {

    @FXML
    private TextField adminName;

    @FXML
    private TextField adminPassword;

    @FXML
    public void GoToAdminFeature(ActionEvent event) throws IOException {
        String username = adminName.getText().trim();
        String password = adminPassword.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            AlertUtil.showWarning("Please enter both username and password");
            return;
        }

        // Validate against database
        if (validateAdminLogin(username, password)) {
            // Login successful
            Stage loginStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            loginStage.close();

            // Get the main stage
            Stage mainStage = (Stage) loginStage.getOwner();

            // Load AdminFeatures
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/smoothieshop/Admin/AdminFeatures.fxml"));
            Parent root = loader.load();

            // Pass data to AdminFeaturesController
            AdminFeaturesController controller = loader.getController();
            controller.setLoggedInUsername(username);

            Scene scene = new Scene(root);
            mainStage.setScene(scene);
            mainStage.setMaximized(true);
            mainStage.setTitle("Admin Dashboard - " + username);
            mainStage.show();

        } else {
            AlertUtil.showError("Invalid username or password");
            adminPassword.clear();
            adminPassword.requestFocus();
        }
    }

    private boolean validateAdminLogin(String username, String password) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();

            // Check if admin table exists
            DatabaseMetaData meta = conn.getMetaData();
            ResultSet tables = meta.getTables(null, null, "admin", null);

            if (!tables.next()) {
                // Table doesn't exist, create it
                createAdminTable(conn);
                // Insert default admin
                insertDefaultAdmin(conn);
            }

            // Query for admin
            String sql = "SELECT id, username, password, full_name FROM admin WHERE username = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            rs = stmt.executeQuery();

            if (rs.next()) {
                String storedPassword = rs.getString("password");
                // For now, simple comparison. You should use PasswordUtil.hashPassword() in production
                if (storedPassword != null && storedPassword.equals(password)) {
                    // Update last login time
                    updateLastLogin(conn, rs.getInt("id"));
                    return true;
                }
            }

            // Fallback: Check hardcoded credentials if table doesn't exist or no match
            if ((username.equals("Yu Yu") && password.equals("123")) ||
                    (username.equals("admin") && password.equals("admin123"))) {
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Login validation error: " + e.getMessage());
            // Fallback to hardcoded credentials on error
            return (username.equals("Yu Yu") && password.equals("123")) ||
                    (username.equals("admin") && password.equals("admin123"));
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return false;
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
        System.out.println("Admin table created successfully");
    }

    private void insertDefaultAdmin(Connection conn) throws SQLException {
        Statement stmt = conn.createStatement();
        String sql = "INSERT IGNORE INTO admin (username, password, full_name) VALUES " +
                "('admin', 'admin123', 'Administrator'), " +
                "('yuyu', '123', 'Yu Yu')";
        stmt.execute(sql);
        System.out.println("Default admin accounts inserted");
    }

    private void updateLastLogin(Connection conn, int adminId) {
        PreparedStatement stmt = null;
        try {
            String sql = "UPDATE admin SET last_login = CURRENT_TIMESTAMP WHERE id = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, adminId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating last login: " + e.getMessage());
        } finally {
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    public void GoToHomePage(ActionEvent actionEvent) {
        // Close only the login popup, homepage remains
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.close();
    }
}