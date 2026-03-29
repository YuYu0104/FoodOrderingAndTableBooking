package org.example.smoothieshop.Manager;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.example.smoothieshop.utils.AlertUtil;
import org.example.smoothieshop.utils.DatabaseUtil;

import java.io.IOException;
import java.sql.*;

public class ManageLoginController {

    @FXML
    private TextField adminName;

    @FXML
    private TextField adminPassword;

    @FXML
    void GoToBackChooseRole(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("org/example/smoothieshop/HomePage/ChooseRole.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.setWidth(600);
        stage.setHeight(430);
        stage.show();
    }




    @FXML
    void GoToManagerFeatures(ActionEvent event) {
        String username = adminName.getText().trim();
        String password = adminPassword.getText().trim();

        // Check if fields are empty
        if (username.isEmpty() || password.isEmpty()) {
            AlertUtil.showWarning("Please enter both username and password");

            return;
        }

        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            connection= DatabaseUtil.getConnection();
            if (connection == null) return;

            // Query to check manager credentials
            String sql = "SELECT * FROM employee WHERE name = ? AND password = ? AND role = 'manager'";
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setString(1, username);
            preparedStatement.setString(2, password);

            resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                // Close the login popup first
                Stage loginStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                loginStage.close();

                FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/smoothieshop/Manager/ManagerFeatures.fxml"));
                Parent root = loader.load();

                // Get the controller and pass data
                ManagerFeaturesController controller = loader.getController();
                controller.setLoggedInUsername(username);// Pass the username


                Stage mainStage = (Stage) loginStage.getOwner();
                Scene scene = new Scene(root);

                // Get screen dimensions and set to full screen
                Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
                mainStage.setX(screenBounds.getMinX());
                mainStage.setY(screenBounds.getMinY());
                mainStage.setWidth(screenBounds.getWidth());
                mainStage.setHeight(screenBounds.getHeight());

                mainStage.setScene(scene);
                mainStage.setTitle("Manager");
                mainStage.show();

            } else {
                AlertUtil.showError("Invalid username,password, or you don't have manager privileges");

            }

        } catch (SQLException | IOException e) {
            e.printStackTrace();
            AlertUtil.showError("An error occurred during login");

        } finally {
            // Close resources
            try {
                if (resultSet != null) resultSet.close();
                if (preparedStatement != null) preparedStatement.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }


}

