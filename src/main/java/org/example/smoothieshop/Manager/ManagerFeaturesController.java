package org.example.smoothieshop.Manager;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import org.example.smoothieshop.HelloApplication;
import org.example.smoothieshop.HomePage.HomePageController;
import org.example.smoothieshop.utils.AlertUtil;

import java.io.IOException;

public class ManagerFeaturesController {
    @FXML
    AnchorPane contentArea;

    @FXML
    private Label userNameLabel;

    @FXML
    private Circle managerCircle;

    private String loggedInUsername;

    // Auto-load Dashboard when controller is initialized
    @FXML
    public void initialize() {
        // Auto-load Dashboard when this controller is created
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(
                    HelloApplication.class.getResource("/org/example/smoothieshop/Dashboard/Dashboard.fxml")
            );
            Parent root = fxmlLoader.load();
            AlignNewLoadedPane(root);
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Setup circle click handler
        if (managerCircle != null) {
            managerCircle.setOnMouseClicked(event -> {
                try {
                    goToHomePageWithManager();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });

            userNameLabel.setOnMouseClicked(event -> {
                try {
                    goToHomePageWithManager();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });

            // Add hover effect
            managerCircle.setOnMouseEntered(event -> {
                managerCircle.setScaleX(1.1);
                managerCircle.setScaleY(1.1);
            });

            managerCircle.setOnMouseExited(event -> {
                managerCircle.setScaleX(1.0);
                managerCircle.setScaleY(1.0);
            });
        }
    }

    // Method to set the logged-in username
    public void setLoggedInUsername(String username) {
        this.loggedInUsername = username;

        String cycleText = getCycleText(username);
        userNameLabel.setText(cycleText);

        // Set dynamic color for circle
        managerCircle.setFill(generateColorFromName(username));
    }

    // Helper method to create cycle text - Show only first letter
    private String getCycleText(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "M";
        }

        String trimmedName = fullName.trim();
        // Show only first letter (e.g., "Manager Name" -> "M")
        return String.valueOf(trimmedName.charAt(0)).toUpperCase();
    }

    // Generate color based on username
    private Color generateColorFromName(String name) {
        if (name == null || name.isEmpty()) {
            return Color.GRAY;
        }

        int hash = Math.abs(name.hashCode());

        double r = ((hash >> 16) & 0xFF) / 255.0;
        double g = ((hash >> 8) & 0xFF) / 255.0;
        double b = (hash & 0xFF) / 255.0;

        return Color.color(r, g, b);
    }

    // Handle click on the circle/avatar to go to homepage
    private void goToHomePageWithManager() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/org/example/smoothieshop/HomePage/HomePage.fxml")
        );
        Parent root = loader.load();

        // Pass manager name to homepage controller
        HomePageController controller = loader.getController();
        controller.showManagerInNavbar(loggedInUsername);

        Stage stage = (Stage) managerCircle.getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    // Add Profile button method
    public void GoToProfile(ActionEvent actionEvent) {
        try {
            // Option A: Use Admin's Profile page (if you want to share)
            FXMLLoader fxmlLoader = new FXMLLoader(
                    getClass().getResource("/org/example/smoothieshop/Profile/Profile.fxml")
            );
            Parent root = fxmlLoader.load();

            // Get the controller as Admin's ProfileController
            org.example.smoothieshop.Admin.AdminFeatures.ProfileController profileController = fxmlLoader.getController();

            if (profileController != null) {
                // Use Platform.runLater to ensure UI is ready
                Platform.runLater(() -> {
                    profileController.setLoggedInUsername(loggedInUsername);
                    // Don't set parent controller since it expects AdminFeaturesController
                });
            }

            AlignNewLoadedPane(root);

        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.showError("Failed to load profile: " + e.getMessage());
        }
    }
    // Menu navigation methods
    public void GoToItemManagement(ActionEvent actionEvent) throws IOException {
        AnchorPane newLoadedPane = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/Item/CRUDItem.fxml"));
        AlignNewLoadedPane(newLoadedPane);
    }

    public void GoToUpdateItem(ActionEvent actionEvent) throws IOException {
        AnchorPane newLoadedPane = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/Item/UpdateItem.fxml"));
        AlignNewLoadedPane(newLoadedPane);
    }

    public void GoToDeleteItem(ActionEvent actionEvent) throws IOException {
        AnchorPane newLoadedPane = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/Item/DeleteItem.fxml"));
        AlignNewLoadedPane(newLoadedPane);
    }

    public void GoToViewItem(ActionEvent actionEvent) throws IOException {
        AnchorPane newLoadedPane = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/Item/ViewItem.fxml"));
        AlignNewLoadedPane(newLoadedPane);
    }

    public void GoToViewOrderDetail(ActionEvent actionEvent) throws IOException {
        AnchorPane newLoadedPane = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/Order/orderDetailView.fxml"));
        AlignNewLoadedPane(newLoadedPane);
    }

    @FXML
    public void GoToHomePage(ActionEvent actionEvent) throws IOException {
        // This is for the Log Out button - reset navbar to default
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/smoothieshop/HomePage/HomePage.fxml"));
        Parent root = loader.load();

        // Reset navbar to show Admin and Employee labels
        HomePageController controller = loader.getController();
        controller.resetNavbar();

        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    public void GoToDashboard(ActionEvent actionEvent) throws IOException {
        Parent newLoadedPane = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/Dashboard/Dashboard.fxml"));
        AlignNewLoadedPane(newLoadedPane);
    }

    public void GoToViewBookedInformation(ActionEvent actionEvent) throws IOException {
        Parent newLoadedPane = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/TableBooking/BookedInformation.fxml"));
        AlignNewLoadedPane(newLoadedPane);
    }

    // You can add more manager-specific methods here
    public void GoToLedBoard(ActionEvent actionEvent) throws IOException {
        Parent newLoadedPane = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/HomePage/LEDBoard.fxml"));
        AlignNewLoadedPane(newLoadedPane);
    }

    public void GoToAddNewItem(ActionEvent actionEvent) throws IOException {
        AnchorPane newLoadedPane = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/Item/AddNewItem.fxml"));
        AlignNewLoadedPane(newLoadedPane);
    }

    public void AlignNewLoadedPane(Parent newContent) {
        // Clear current content
        contentArea.getChildren().clear();

        // Add the new content
        contentArea.getChildren().add(newContent);

        // Anchor all sides to 0
        AnchorPane.setTopAnchor(newContent, 0.0);
        AnchorPane.setBottomAnchor(newContent, 0.0);
        AnchorPane.setLeftAnchor(newContent, 0.0);
        AnchorPane.setRightAnchor(newContent, 0.0);

        // Make it expand to fit parent if possible
        if (newContent instanceof Region region) {
            region.setMinWidth(0);
            region.setMinHeight(0);
            region.setPrefWidth(Region.USE_COMPUTED_SIZE);
            region.setPrefHeight(Region.USE_COMPUTED_SIZE);

            region.prefWidthProperty().bind(contentArea.widthProperty());
            region.prefHeightProperty().bind(contentArea.heightProperty());
        }
    }
}