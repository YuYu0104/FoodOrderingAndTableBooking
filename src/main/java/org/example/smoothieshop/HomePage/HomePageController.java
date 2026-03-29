package org.example.smoothieshop.HomePage;

import javafx.animation.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.example.smoothieshop.Admin.AdminFeatures.AdminFeaturesController;
import org.example.smoothieshop.Manager.ManagerFeaturesController;
import org.example.smoothieshop.Staff.StaffFeaturesController;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class HomePageController implements Initializable {

    @FXML
    public Label forLedText;

    @FXML
    private Circle adminCircle;

    @FXML
    private Label adminCycleLabel;

    @FXML
    private Label adminNavLabel;

    @FXML
    private Label employeeNavLabel;

    @FXML
    private Label helpNavLabel;

    @FXML
    private HBox navHBox;

    @FXML
    private AnchorPane sliderPane; // Added for sliding animation

    private String message = "   🎉 Welcome to Mandalay Mix & Bake! Fresh Smoothies & Cakes made with love!    ";
    private final DropShadow shadow = new DropShadow(20, Color.rgb(0, 0, 0, 0.4));
    private final DropShadow hoverShadow = new DropShadow(35, Color.rgb(255, 107, 107, 0.4));

    // Sliding animation variables
    private static final int CARD_WIDTH = 360; // card width (200) + margin (137-519 = 382) ≈ 416
    private static final int TOTAL_CARDS = 9; // 4 original + 4 duplicates
    private static final int VISIBLE_CARDS = 4;
    private int currentIndex = 0;

    public void handleLabelMouseEnter(MouseEvent event) {
        Label label = (Label) event.getSource();
        label.setStyle(
                "-fx-text-fill: #ff6b6b; -fx-font-size: 20px; -fx-cursor: hand; -fx-font-weight: bold;"
        );
        label.setEffect(hoverShadow);
    }

    public void handleLabelMouseExit(MouseEvent event) {
        Label label = (Label) event.getSource();
        label.setStyle("-fx-text-fill: #3b4c2a; -fx-font-size: 18px; -fx-cursor: hand; -fx-font-weight: bold;");
        label.setEffect(null);
    }


    @FXML
    private void handleMouseEnter(MouseEvent event) {
        ImageView image = (ImageView) event.getSource();
        image.setEffect(shadow);
        image.setScaleX(1.1);
        image.setScaleY(1.1);
    }

    @FXML
    private void handleMouseExit(MouseEvent event) {
        ImageView image = (ImageView) event.getSource();
        image.setEffect(null);
        image.setScaleX(1.0);
        image.setScaleY(1.0);
    }

    @FXML
    private void handleProductHover(MouseEvent event) {
        AnchorPane card = (AnchorPane) event.getSource();
        card.setStyle("-fx-background-color: #F8FFE8; -fx-background-radius: 150; -fx-border-color: #ff6b6b; -fx-border-radius: 150; -fx-border-width: 2;");
        card.setScaleX(1.10);
        card.setScaleY(1.10);
    }

    @FXML
    private void handleProductExit(MouseEvent event) {
        AnchorPane card = (AnchorPane) event.getSource();
        card.setStyle("-fx-background-color: #E9F5D0; -fx-background-radius: 150; -fx-border-color: transparent; -fx-border-radius: 150;");
        card.setScaleX(1.0);
        card.setScaleY(1.0);
    }

    public void GoToHomePage(MouseEvent mouseEvent) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/smoothieshop/HomePage/HomePage.fxml"));
        Parent root = loader.load();

        HomePageController controller = loader.getController();
        controller.resetNavbar();

        Stage stage = (Stage) ((Node) mouseEvent.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    public void GoToMenuAndOrder(MouseEvent mouseEvent) throws IOException {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/Menu/MenuCard.fxml"));
            Stage newStage = new Stage();
            newStage.setTitle("Menu & Order");
            newStage.setMaximized(true);
            Scene scene = new Scene(root);
            newStage.setScene(scene);
            newStage.show();
            Stage currentStage = (Stage) ((Node) mouseEvent.getSource()).getScene().getWindow();
            currentStage.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void GoToAdminLogin(MouseEvent mouseEvent) throws IOException {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/Admin/AdminLogin.fxml"));
            Stage loginStage = new Stage();
            loginStage.setTitle("Admin Login");
            Scene scene = new Scene(root);
            loginStage.setScene(scene);
            loginStage.initModality(Modality.APPLICATION_MODAL);
            loginStage.initOwner(((Node) mouseEvent.getSource()).getScene().getWindow());
            loginStage.setWidth(600);
            loginStage.setHeight(430);
            loginStage.setResizable(false);
            loginStage.centerOnScreen();
            loginStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void GoToChooseRole(MouseEvent mouseEvent) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/smoothieshop/HomePage/ChooseRole.fxml"));
        Parent root = loader.load();
        Stage chooseRoleStage = new Stage();
        chooseRoleStage.setTitle("Employee Login - Choose Role");
        Scene scene = new Scene(root);
        chooseRoleStage.setScene(scene);
        chooseRoleStage.initModality(Modality.APPLICATION_MODAL);
        chooseRoleStage.initOwner(((Node) mouseEvent.getSource()).getScene().getWindow());
        chooseRoleStage.setWidth(600);
        chooseRoleStage.setHeight(430);
        chooseRoleStage.setResizable(false);
        chooseRoleStage.centerOnScreen();
        chooseRoleStage.show();
    }

    public void GoToOrder(ActionEvent actionEvent) throws IOException {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/Menu/MenuCard.fxml"));
            Stage newStage = new Stage();
            newStage.setTitle("Menu & Order");
            newStage.setMaximized(true);
            Scene scene = new Scene(root);
            newStage.setScene(scene);
            newStage.show();
            Stage currentStage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
            currentStage.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private AnchorPane ImageTran;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // LED text animation
        Timeline timeline = new Timeline(new KeyFrame(Duration.millis(200), event -> {
            message = message.substring(1) + message.charAt(0);
            forLedText.setText(message);
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();

        // Reset image position
        if (ImageTran != null) {
            ImageTran.setTranslateX(0);
            ImageTran.setTranslateY(0);
        }

        // Setup admin circle click handlers and hover effects
        if (adminCircle != null) {
            // Click handler
            adminCircle.setOnMouseClicked(event -> handleCircleClick());
            adminCycleLabel.setOnMouseClicked(event -> handleCircleClick());


            adminCircle.setStroke(Color.WHITE);
            adminCircle.setStrokeWidth(2);

            adminCircle.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.3)));
            // Hover effect
            adminCircle.setOnMouseEntered(e -> {
                adminCircle.setScaleX(1.15);
                adminCircle.setScaleY(1.15);
            });

            adminCircle.setOnMouseExited(e -> {
                adminCircle.setScaleX(1.0);
                adminCircle.setScaleY(1.0);
            });
        }

        // Initialize sliding animation for product cards
        if (sliderPane != null) {
            initializeSlidingAnimation();
        }
    }

    private void initializeSlidingAnimation() {
        // Infinite sliding every 3 seconds
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.seconds(3), e -> slideNext())
        );
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void slideNext() {
        currentIndex++;

        double targetX = -currentIndex * CARD_WIDTH;

        TranslateTransition tt = new TranslateTransition(Duration.millis(900), sliderPane);
        tt.setToX(targetX);
        tt.setInterpolator(Interpolator.EASE_BOTH);

        tt.setOnFinished(event -> {
            if (currentIndex >= TOTAL_CARDS - VISIBLE_CARDS + 1) {
                sliderPane.setTranslateX(0);
                currentIndex = 0;
            }
        });

        tt.play();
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


    private void handleCircleClick() {
        try {
            goBackToLoggedInFeatures();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Method to show admin name in navbar when logged in
    public void showAdminInNavbar(String adminName) {
        showUserInNavbar(adminName, "admin");
    }

    // Method to show manager name in navbar when logged in
    public void showManagerInNavbar(String managerName) {
        showUserInNavbar(managerName, "manager");
    }

    // Method to show staff name in navbar when logged in
    public void showStaffInNavbar(String staffName) {
        if (adminCircle != null && adminCycleLabel != null) {
            adminCircle.setVisible(true);
            adminCycleLabel.setVisible(true);

            String cycleText = getFirstLetter(staffName);
            adminCycleLabel.setText(cycleText);
            adminCycleLabel.setUserData(staffName + "|staff");

            // Hide Admin and Employee navigation labels
            if (adminNavLabel != null) {
                adminNavLabel.setVisible(false);
                adminNavLabel.setManaged(false);
            }
            if (employeeNavLabel != null) {
                employeeNavLabel.setVisible(false);
                employeeNavLabel.setManaged(false);
            }


        }
    }

    // Common method to show user in navbar
    private void showUserInNavbar(String userName, String userRole) {
        if (adminCircle != null && adminCycleLabel != null) {
            // Show the circle and label
            adminCircle.setVisible(true);
            adminCycleLabel.setVisible(true);

            // Show only first letter (e.g., "Yu Yu" -> "Y")
            String cycleText = getFirstLetter(userName);
            adminCycleLabel.setText(cycleText);

            // Store user info for reference
            adminCycleLabel.setUserData(userName + "|" + userRole);

            // Hide Admin and Employee navigation labels
            if (adminNavLabel != null) {
                adminNavLabel.setVisible(false);
                adminNavLabel.setManaged(false);
            }
            if (employeeNavLabel != null) {
                employeeNavLabel.setVisible(false);
                employeeNavLabel.setManaged(false);
            }

            // Move circle to a better position when admin/employee labels are hidden
            adminCircle.setLayoutX(1465);
            adminCycleLabel.setLayoutX(1460);
        }
    }

    // Method to reset navbar (show Admin and Employee labels)
    public void resetNavbar() {
        if (adminNavLabel != null) {
            adminNavLabel.setVisible(true);
            adminNavLabel.setManaged(true);
        }
        if (employeeNavLabel != null) {
            employeeNavLabel.setVisible(true);
            employeeNavLabel.setManaged(true);
        }

        // Hide circle and label
        if (adminCircle != null) {
            adminCircle.setVisible(false);
            adminCycleLabel.setVisible(false);

            // Reset to original position
            adminCircle.setLayoutX(1545);
            adminCycleLabel.setLayoutX(1538);
        }
    }

    // Get only first letter
    private String getFirstLetter(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "U"; // U for User
        }

        String trimmedName = fullName.trim();
        return String.valueOf(trimmedName.charAt(0)).toUpperCase();
    }

    private void goBackToLoggedInFeatures() throws IOException {
        String userData = (String) adminCycleLabel.getUserData();
        if (userData != null) {
            String[] parts = userData.split("\\|");
            String userName = parts[0];
            String userRole = parts.length > 1 ? parts[1] : "admin";

            switch (userRole) {
                case "admin":
                    goBackToAdminFeatures(userName);
                    break;
                case "manager":
                    goBackToManagerFeatures(userName);
                    break;
                case "staff":
                    goBackToStaffFeatures(userName);
                    break;
            }
        }
    }

    private void goBackToAdminFeatures(String adminName) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/org/example/smoothieshop/Admin/AdminFeatures.fxml")
        );
        Parent root = loader.load();

        AdminFeaturesController controller = loader.getController();
        controller.setLoggedInUsername(adminName);

        Stage stage = (Stage) adminCircle.getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    private void goBackToManagerFeatures(String managerName) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/org/example/smoothieshop/Manager/ManagerFeatures.fxml")
        );
        Parent root = loader.load();

        ManagerFeaturesController controller = loader.getController();
        controller.setLoggedInUsername(managerName);

        Stage stage = (Stage) adminCircle.getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    private void goBackToStaffFeatures(String staffName) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/org/example/smoothieshop/Staff/StaffFeatures.fxml")
        );
        Parent root = loader.load();

        StaffFeaturesController controller = loader.getController();
        controller.setLoggedInUsername(staffName);

        Stage stage = (Stage) adminCircle.getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    public void GoToAbout(MouseEvent mouseEvent) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/HomePage/AboutShop.fxml"));
        Stage stage = (Stage) ((Node) mouseEvent.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }
    public void GoToUserManual(MouseEvent mouseEvent) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/HomePage/userManual.fxml"));
        Stage stage = (Stage) ((Node) mouseEvent.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);

        // Maximize to full screen
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        stage.setX(screenBounds.getMinX());
        stage.setY(screenBounds.getMinY());
        stage.setWidth(screenBounds.getWidth());
        stage.setHeight(screenBounds.getHeight());

        stage.show();
    }
    public void GoToTableBooking(MouseEvent mouseEvent) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/TableBooking/TableBooking.fxml"));
        Stage stage = (Stage) ((Node) mouseEvent.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

}