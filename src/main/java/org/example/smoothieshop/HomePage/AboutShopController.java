package org.example.smoothieshop.HomePage;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class AboutShopController {

    public void goBack(ActionEvent actionEvent) throws IOException {
        Parent root = FXMLLoader.load(
                getClass().getResource("/org/example/smoothieshop/HomePage/HomePage.fxml")
        );
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }
}
