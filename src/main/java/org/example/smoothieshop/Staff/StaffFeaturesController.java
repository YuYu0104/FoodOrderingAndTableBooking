package org.example.smoothieshop.Staff;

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
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import org.example.smoothieshop.HomePage.HomePageController;
import org.example.smoothieshop.Order.OrderViewController;
import org.example.smoothieshop.utils.AlertUtil;

import java.io.IOException;

public class StaffFeaturesController {
    @FXML
    private AnchorPane contentArea;

    @FXML
    private Label userNameLabel;

    @FXML
    private Circle staffCircle;

    private String loggedInUsername;

    @FXML
    public void initialize() {
        // Setup circle click handler
        if (staffCircle != null) {
            staffCircle.setOnMouseClicked(event -> {
                try {
                    goToHomePageWithStaff();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });

            userNameLabel.setOnMouseClicked(event -> {
                try {
                    goToHomePageWithStaff();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });

            // Add hover effect
            staffCircle.setOnMouseEntered(event -> {
                staffCircle.setScaleX(1.1);
                staffCircle.setScaleY(1.1);
            });

            staffCircle.setOnMouseExited(event -> {
                staffCircle.setScaleX(1.0);
                staffCircle.setScaleY(1.0);
            });
        }
    }

    // Method to set the logged-in username
    public void setLoggedInUsername(String username) {
        this.loggedInUsername = username;

        String cycleText = getCycleText(username);
        userNameLabel.setText(cycleText);

        // Set dynamic color for circle
        staffCircle.setFill(generateColorFromName(username));
    }

    // Helper method to create cycle text - Show only first letter
    private String getCycleText(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "S";
        }

        String trimmedName = fullName.trim();
        // Show only first letter (e.g., "Staff Name" -> "S")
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

    // Add Profile button method
    public void GoToProfile(ActionEvent actionEvent) {
        try {
            // Use Staff's profile page
            FXMLLoader fxmlLoader = new FXMLLoader(
                    getClass().getResource("/org/example/smoothieshop/Staff/Staff.fxml")
            );
            Parent root = fxmlLoader.load();

            // Get the controller
            StaffProfileController profileController = fxmlLoader.getController();

            if (profileController != null) {
                // Use Platform.runLater to ensure UI is ready
                Platform.runLater(() -> {
                    profileController.setLoggedInUsername(loggedInUsername);
                });
            }

            AlignNewLoadedPane(root);

        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.showError("Failed to load profile: " + e.getMessage());
        }
    }

    // Handle click on the circle/avatar to go to homepage
    private void goToHomePageWithStaff() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/org/example/smoothieshop/HomePage/HomePage.fxml")
        );
        Parent root = loader.load();

        // Pass staff name to homepage controller
        HomePageController controller = loader.getController();
        controller.showStaffInNavbar(loggedInUsername);

        Stage stage = (Stage) staffCircle.getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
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

    public void GoToOrderConfirm(ActionEvent actionEvent) throws IOException {
        Parent newLoadedPane = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/Order/OrderView.fxml"));
        AlignNewLoadedPane(newLoadedPane);
    }
    // In your Staff Feature controller where you navigate to OrderView:
    public void goToOrderView(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/org/example/smoothieshop/Order/OrderView.fxml"
        ));
        Parent root = loader.load();

        // Get the OrderViewController and set any needed data
        OrderViewController controller = loader.getController();
        // controller.setLoggedInUsername(username); // If needed

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setMaximized(true); // Ensure window is maximized
        stage.show();
    }

    public void GoToViewTableBooking(ActionEvent actionEvent) throws IOException {
        Parent newLoadedPane = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/TableBooking/BookedInformation.fxml"));
        AlignNewLoadedPane(newLoadedPane);
    }

    // You can add more staff-specific methods here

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