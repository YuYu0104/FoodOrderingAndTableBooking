package org.example.smoothieshop.HomePage;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class ChooseRoleController {

    @FXML
    void GoToManagerFeatures(ActionEvent event) throws IOException {


        Parent root = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/Manager/ManagerLogin.fxml"));


        // Get the current stage and replace the scene
        Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        currentStage.setScene(scene);

        // Set size and center if needed
        currentStage.setWidth(600);
        currentStage.setHeight(430);
        currentStage.setResizable(false);
        currentStage.centerOnScreen();
        currentStage.setTitle("Manager Login");
    }

    @FXML
    void GoToStaffFeatures(ActionEvent event) throws IOException {

        // Load the StaffLogin FXML

        Parent root = FXMLLoader.load(
                getClass().getResource("/org/example/smoothieshop/Staff/StaffLogin.fxml")
        );

        // Get the current stage and replace the scene
        Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        currentStage.setScene(scene);

        // Set size and center if needed
        currentStage.setWidth(600);
        currentStage.setHeight(430);
        currentStage.setResizable(false);
        currentStage.centerOnScreen();
        currentStage.setTitle("Staff login");
    }

    @FXML
    public void GoToHomePage(ActionEvent actionEvent) throws IOException {

        Parent root = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/HomePage/HomePage.fxml"));
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

}