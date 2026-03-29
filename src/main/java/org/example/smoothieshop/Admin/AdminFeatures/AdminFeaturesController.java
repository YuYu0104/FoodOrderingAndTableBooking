package org.example.smoothieshop.Admin.AdminFeatures;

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

public class AdminFeaturesController {

    @FXML
    AnchorPane contentArea;

    @FXML
    private Label userNameLabel;

    @FXML
    private Circle logoutCircle;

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
        if (logoutCircle != null) {
            logoutCircle.setOnMouseClicked(event -> {
                try {
                    goToHomePageWithAdmin();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });

            userNameLabel.setOnMouseClicked(event -> {
                try {
                    goToHomePageWithAdmin();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });

            // Add hover effect to match homepage
            logoutCircle.setOnMouseEntered(event -> {
                logoutCircle.setScaleX(1.1);
                logoutCircle.setScaleY(1.1);
            });

            logoutCircle.setOnMouseExited(event -> {
                logoutCircle.setScaleX(1.0);
                logoutCircle.setScaleY(1.0);
            });
        }
    }

    // Show login name as cycle
    public void setLoggedInUsername(String username) {
        this.loggedInUsername = username;

        String cycleText = getCycleText(username);
        userNameLabel.setText(cycleText);

        // Dynamic color
        logoutCircle.setFill(generateColorFromName(username));
    }

    // Helper method to create cycle text
    // Helper method to create cycle text - Show only first letter
    private String getCycleText(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "A";
        }

        String trimmedName = fullName.trim();
        // Show only first letter (e.g., "Yu Yu" -> "Y")
        return String.valueOf(trimmedName.charAt(0)).toUpperCase();
    }

    // Handle click on the cycle/avatar to go to homepage with admin name

    // Existing methods...
    public void GoToAddNewEmployee(ActionEvent actionEvent) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                HelloApplication.class.getResource("/org/example/smoothieshop/Employee/AddNewEmployee.fxml")
        );
        Parent root = fxmlLoader.load();
        AlignNewLoadedPane(root);
    }

    public void GoToEmployeeManagement(ActionEvent actionEvent) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                HelloApplication.class.getResource("/org/example/smoothieshop/Employee/CRUDEmployee.fxml")
        );
        Parent root = fxmlLoader.load();
        AlignNewLoadedPane(root);
    }

    public void GoToItemManagement(ActionEvent actionEvent) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                HelloApplication.class.getResource("/org/example/smoothieshop/Item/CRUDItem.fxml")
        );
        Parent root = fxmlLoader.load();
        AlignNewLoadedPane(root);
    }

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

    public void GoToUpdateEmployeeInformation(ActionEvent actionEvent) throws IOException {
        AnchorPane newLoadedPane = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/Employee/UpdateEmployeeInformation.fxml"));
        AlignNewLoadedPane(newLoadedPane);
    }

    public void GoToDeleteEmployee(ActionEvent actionEvent) throws IOException {
        AnchorPane newLoadedPane = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/Employee/DeleteEmployee.fxml"));
        AlignNewLoadedPane(newLoadedPane);
    }

    public void GoToViewEmployee(ActionEvent actionEvent) throws IOException {
        AnchorPane newLoadedPane = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/Employee/ViewEmployee.fxml"));
        AlignNewLoadedPane(newLoadedPane);
    }

    public void GoToAddNewItem(ActionEvent actionEvent) throws IOException {
        AnchorPane newLoadedPane = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/Item/AddNewItem.fxml"));
        AlignNewLoadedPane(newLoadedPane);
    }

    public void GoToUpdateItem(ActionEvent actionEvent) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                HelloApplication.class.getResource("/org/example/smoothieshop/Item/UpdateItem.fxml")
        );
        Parent root = fxmlLoader.load();
        AlignNewLoadedPane(root);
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
    void GoToDashboard(ActionEvent event) throws IOException {
        Parent newLoadedPane = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/Dashboard/Dashboard.fxml"));
        AlignNewLoadedPane(newLoadedPane);
    }

    // In AdminFeaturesController, update the goToHomePageWithAdmin method:

    private void goToHomePageWithAdmin() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/org/example/smoothieshop/HomePage/HomePage.fxml")
        );
        Parent root = loader.load();

        // Pass admin name to homepage controller
        HomePageController controller = loader.getController();
        controller.showAdminInNavbar(loggedInUsername);

        Stage stage = (Stage) logoutCircle.getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    // Also update the GoToHomePage method for the Log Out button:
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
    // Add this method to AdminFeaturesController.java
    public void GoToProfile(ActionEvent actionEvent) throws IOException {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(
                    getClass().getResource("/org/example/smoothieshop/Profile/Profile.fxml")
            );
            Parent root = fxmlLoader.load();

            // Get the controller
            ProfileController profileController = fxmlLoader.getController();

            if (profileController != null) {
                // Use Platform.runLater to ensure UI is ready
                Platform.runLater(() -> {
                    profileController.setLoggedInUsername(loggedInUsername);
                    profileController.setParentController(this);
                });
            }

            AlignNewLoadedPane(root);

        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.showError("Failed to load profile: " + e.getMessage());
        }
    }
    public void ChangeLedBoardText(ActionEvent actionEvent) throws IOException {
        Parent newLoadedPane = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/HomePage/LEDBoard.fxml"));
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



}}