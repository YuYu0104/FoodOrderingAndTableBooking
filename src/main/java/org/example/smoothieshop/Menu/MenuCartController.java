package org.example.smoothieshop.Menu;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PrinterJob;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import org.example.smoothieshop.utils.AlertUtil;
import org.example.smoothieshop.utils.DatabaseUtil;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class MenuCartController implements Initializable {

    @FXML
    private GridPane menuGrid;
    @FXML
    private Label totalLabel;
    @FXML
    private Button checkoutButton;
    @FXML
    private ScrollPane scrollPane;
    @FXML
    private VBox cartContainer;
    @FXML
    private ScrollPane cartScrollPane;
    @FXML
    private VBox mainContainer;
    @FXML
    private TextField searchField;
    @FXML
    private HBox searchContainer;
    @FXML
    public Label forLedText;

    // New labels for detailed breakdown
    @FXML
    private Label subtotalLabel;
    @FXML
    private Label discountLabel;
    @FXML
    private Label taxLabel;

    private ObservableList<CartItem> cartItems = FXCollections.observableArrayList();
    private List<MenuItemCard> menuItemCards = new ArrayList<>();
    private VBox cartItemsBox;

    // Tax and discount constants
    private static final double TAX_RATE = 0.05; // 5% tax
    private static final double DISCOUNT_THRESHOLD = 50000.0;
    private static final double DISCOUNT_AMOUNT = 5000.0;
    private double discountApplied = 0;

    public String message = "    Today's Special Menu - Try Our Freshly Baked Croissants & Smoothie!    ";

    private String loadTextFromDatabase() {
        String text = "";
        try {
            Connection conn = DatabaseUtil.getConnection();
            String sql = "SELECT text_content FROM text_data WHERE id = 1";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    text = rs.getString("text_content");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return text;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        String storedText = loadTextFromDatabase();
        message = "  " + storedText + "  ";

        Timeline timeline = new Timeline(new KeyFrame(Duration.millis(200), event -> {
            message = message.substring(1) + message.charAt(0);
            forLedText.setText(message);
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();

        setupLayout();
        setupScrollPane();
        setupSearchBar();
        loadMenuItems();
        setupCartDisplay();
        setupCheckoutButton();
    }

    private void setupLayout() {
        // Layout setup controlled by FXML
    }

    private void setupScrollPane() {
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        if (cartScrollPane != null) {
            cartScrollPane.setFitToWidth(true);
            cartScrollPane.setFitToHeight(true);
        }
    }

    private void setupSearchBar() {
        if (searchField != null) {
            setupSearchFunctionality();
        } else {
            createSearchBarProgrammatically();
        }
    }

    private void setupSearchFunctionality() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filterMenuItems(newValue);
        });
        searchField.setOnAction(event -> {
            filterMenuItems(searchField.getText());
        });
    }

    @FXML
    private void clearSearch(ActionEvent event) {
        if (searchField != null) {
            searchField.clear();
            filterMenuItems("");
        }
    }

    private void createSearchBarProgrammatically() {
        HBox searchBox = new HBox(10);
        searchBox.setPadding(new Insets(15, 20, 15, 20));
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-width: 0 0 1 0;");

        Label searchLabel = new Label("Search:");
        searchLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        HBox searchFieldContainer = new HBox();
        searchFieldContainer.setAlignment(Pos.CENTER_RIGHT);
        searchFieldContainer.setStyle("-fx-background-color: white; -fx-border-color: #ccc; -fx-border-radius: 4;");

        searchField = new TextField();
        searchField.setPromptText("Search menu items by name...");
        searchField.setPrefWidth(350);
        searchField.setPrefHeight(35);
        searchField.setStyle("-fx-font-size: 14px; -fx-padding: 5 30 5 10; -fx-background-color: transparent; -fx-border-width: 0;");

        Button clearButton = new Button("✕");
        clearButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #666; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 0;");
        clearButton.setPrefSize(100, 100);
        clearButton.setOnAction(event -> {
            searchField.clear();
            filterMenuItems("");
        });

        searchFieldContainer.getChildren().addAll(searchField, clearButton);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchBox.getChildren().addAll(searchLabel, searchFieldContainer);

        if (mainContainer != null) {
            mainContainer.getChildren().add(0, searchBox);
        }
        setupSearchFunctionality();
    }

    private void filterMenuItems(String searchText) {
        menuGrid.getChildren().clear();
        int row = 0;
        int col = 0;
        int maxCols = 4;

        List<MenuItemCard> filteredCards = menuItemCards.stream()
                .filter(card -> matchesSearch(card, searchText.toLowerCase().trim()))
                .collect(Collectors.toList());

        for (MenuItemCard card : filteredCards) {
            GridPane.setMargin(card, new Insets(5));
            menuGrid.add(card, col, row);
            col++;
            if (col >= maxCols) {
                col = 0;
                row++;
            }
        }

        if (filteredCards.isEmpty() && !searchText.isEmpty()) {
            showNoResultsMessage(searchText);
        }
    }

    private boolean matchesSearch(MenuItemCard card, String searchText) {
        if (searchText.isEmpty()) return true;
        if (card.getName().toLowerCase().contains(searchText)) return true;
        if (card.getSource() != null && card.getSource().toLowerCase().contains(searchText)) return true;
        try {
            double searchPrice = Double.parseDouble(searchText);
            if (card.getPrice() <= searchPrice) return true;
        } catch (NumberFormatException e) {}
        return false;
    }

    private void showNoResultsMessage(String searchText) {
        Label noResultsLabel = new Label("No items found for: \"" + searchText + "\"");
        noResultsLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        noResultsLabel.setStyle("-fx-text-fill: #666; -fx-alignment: center;");
        noResultsLabel.setPadding(new Insets(50));
        menuGrid.getChildren().clear();
        menuGrid.add(noResultsLabel, 0, 0, 4, 1);
    }

    private void setupCartDisplay() {
        if (cartContainer != null) {
            cartItemsBox = new VBox(8);
            cartItemsBox.setPadding(new Insets(12));
            cartItemsBox.setStyle("-fx-background-color: #D0E6B1;");
            cartItemsBox.setMaxWidth(Double.MAX_VALUE);

            Label cartTitle = new Label("Your Order");
            cartTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
            cartTitle.setPadding(new Insets(20, 0, 12, 20));

            // Summary section
            VBox summaryBox = new VBox(8);
            summaryBox.setPadding(new Insets(15));
            summaryBox.setStyle("-fx-background-color: white; -fx-border-color: #27ae60; -fx-border-width: 2; -fx-border-radius: 5;");

            Label summaryTitle = new Label("Order Summary:");
            summaryTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
            summaryTitle.setStyle("-fx-text-fill: #2c3e50;");

            // Subtotal row
            HBox subtotalRow = new HBox();
            subtotalRow.setAlignment(Pos.CENTER_LEFT);
            Label subtotalText = new Label("Subtotal:");
            subtotalText.setStyle("-fx-font-size: 13;");
            HBox.setHgrow(subtotalText, Priority.ALWAYS);
            subtotalLabel = new Label("$0.00");
            subtotalLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13;");
            subtotalRow.getChildren().addAll(subtotalText, subtotalLabel);

            // Discount row
            HBox discountRow = new HBox();
            discountRow.setAlignment(Pos.CENTER_LEFT);
            Label discountText = new Label("Discount:");
            discountText.setStyle("-fx-font-size: 13;");
            HBox.setHgrow(discountText, Priority.ALWAYS);
            discountLabel = new Label("-$0.00");
            discountLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold; -fx-font-size: 13;");
            discountRow.getChildren().addAll(discountText, discountLabel);

            // Tax row
            HBox taxRow = new HBox();
            taxRow.setAlignment(Pos.CENTER_LEFT);
            Label taxText = new Label("Tax (5%):");
            taxText.setStyle("-fx-font-size: 13;");
            HBox.setHgrow(taxText, Priority.ALWAYS);
            taxLabel = new Label("$0.00");
            taxLabel.setStyle("-fx-font-size: 13;");
            taxRow.getChildren().addAll(taxText, taxLabel);

            Separator separator = new Separator();

            // Total row
            HBox totalRow = new HBox();
            totalRow.setAlignment(Pos.CENTER_LEFT);
            Label totalText = new Label("Total:");
            totalText.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");
            HBox.setHgrow(totalText, Priority.ALWAYS);
            totalLabel = new Label("$0.00");
            totalLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: #27ae60;");
            totalRow.getChildren().addAll(totalText, totalLabel);

            summaryBox.getChildren().addAll(summaryTitle, subtotalRow, discountRow, taxRow, separator, totalRow);

            checkoutButton = new Button("Buy Now");
            checkoutButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-font-size: 16; -fx-padding: 12;");
            checkoutButton.setMaxWidth(Double.MAX_VALUE);

            ScrollPane cartScroll = new ScrollPane(cartItemsBox);
            cartScroll.setFitToWidth(true);
            cartScroll.setPrefHeight(400);
            cartScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
            cartScroll.setPadding(new Insets(0));
            cartItemsBox.prefWidthProperty().bind(cartScroll.widthProperty().subtract(20));

            VBox cartContent = new VBox();
            cartContent.setSpacing(10);
            cartContent.getChildren().addAll(cartTitle, cartScroll, summaryBox, checkoutButton);

            cartContainer.getChildren().add(cartContent);
            setupCheckoutButton();
        }
    }

    private void loadMenuItems() {
        try {
            Connection conn = DatabaseUtil.getConnection();

            String sql = "SELECT * FROM item";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            menuGrid.setPadding(new Insets(20));
            menuGrid.setHgap(20);
            menuGrid.setVgap(20);
            menuGrid.setStyle("-fx-background-color: #D0E6B1");

            int row = 0;
            int col = 0;
            int maxCols = 4;

            while (rs.next()) {
                MenuItemCard card = createMenuItemCard(rs);
                menuItemCards.add(card);
                GridPane.setMargin(card, new Insets(5));
                menuGrid.add(card, col, row);
                col++;
                if (col >= maxCols) {
                    col = 0;
                    row++;
                }
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Failed to load menu item:");
        }
    }

    private MenuItemCard createMenuItemCard(ResultSet rs) throws SQLException {
        int itemId = rs.getInt("item_id");
        String name = rs.getString("name");
        double price = rs.getDouble("price");
        String imagePath = rs.getString("image_path");
        String source = rs.getString("source");
        String stock = rs.getString("stock");
        return new MenuItemCard(itemId, name, price, imagePath, source, stock, this);
    }

    public void addToCart(CartItem cartItem) {
        for (CartItem item : cartItems) {
            if (item.getItemId() == cartItem.getItemId()) {
                int newQuantity = item.getQuantity() + cartItem.getQuantity();
                if (newQuantity <= getAvailableStockForItem(cartItem.getItemId())) {
                    item.setQuantity(newQuantity);
                    updateCartDisplay();
                    updateTotal();
                } else {
                    AlertUtil.showWarning("Cannot add more");
                }
                return;
            }
        }
        cartItems.add(cartItem);
        updateCartDisplay();
        updateTotal();
    }

    private int getAvailableStockForItem(int itemId) {
        for (MenuItemCard card : menuItemCards) {
            if (card.getItemId() == itemId) {
                try {
                    return Integer.parseInt(card.getStock());
                } catch (NumberFormatException e) {
                    return 0;
                }
            }
        }
        return 0;
    }

    public void removeFromCart(int itemId) {
        cartItems.removeIf(item -> item.getItemId() == itemId);
        updateCartDisplay();
        updateTotal();
    }

    private void updateCartDisplay() {
        if (cartItemsBox == null) return;
        cartItemsBox.getChildren().clear();

        for (CartItem item : cartItems) {
            HBox cartItemBox = createCartItemBox(item);
            cartItemsBox.getChildren().add(cartItemBox);
        }

        if (cartItems.isEmpty()) {
            Label emptyLabel = new Label("Your cart is empty");
            emptyLabel.setAlignment(Pos.CENTER);
            emptyLabel.setStyle("-fx-text-fill: #666; -fx-font-style: italic;");
            cartItemsBox.getChildren().add(emptyLabel);
        }
    }

    private HBox createCartItemBox(CartItem item) {
        HBox itemBox = new HBox(8);
        itemBox.setPadding(new Insets(8));
        itemBox.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; -fx-border-width: 1; -fx-border-radius: 5;");
        itemBox.setAlignment(Pos.CENTER_LEFT);
        itemBox.setMaxWidth(Double.MAX_VALUE);

        VBox detailsBox = new VBox(3);
        HBox.setHgrow(detailsBox, Priority.ALWAYS);

        Label nameLabel = new Label(item.getName());
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        nameLabel.setStyle("-fx-text-fill: #333;");
        nameLabel.setWrapText(true);
        nameLabel.setMaxWidth(200);

        HBox priceQtyBox = new HBox(5);
        priceQtyBox.setAlignment(Pos.CENTER_LEFT);
        Label priceLabel = new Label(String.format("$%.2f", item.getPrice()));
        priceLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 11));
        priceLabel.setStyle("-fx-text-fill: #666;");
        Label multiplyLabel = new Label("x");
        multiplyLabel.setFont(Font.font("Arial", 10));
        multiplyLabel.setStyle("-fx-text-fill: #666;");
        Label qtyLabel = new Label(String.valueOf(item.getQuantity()));
        qtyLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        qtyLabel.setStyle("-fx-text-fill: #333;");
        Label equalsLabel = new Label("=");
        equalsLabel.setFont(Font.font("Arial", 10));
        equalsLabel.setStyle("-fx-text-fill: #666;");
        Label totalLabel = new Label(String.format("$%.2f", item.getPrice() * item.getQuantity()));
        totalLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        totalLabel.setStyle("-fx-text-fill: #2E7D32;");
        priceQtyBox.getChildren().addAll(priceLabel, multiplyLabel, qtyLabel, equalsLabel, totalLabel);

        int availableStock = getAvailableStockForItem(item.getItemId());
        Label stockLabel = new Label("Stock: " + availableStock);
        stockLabel.setFont(Font.font("Arial", 9));
        stockLabel.setStyle("-fx-text-fill: #666;");

        detailsBox.getChildren().addAll(nameLabel, priceQtyBox, stockLabel);

        // Add discount indicator if applicable
        double subtotal = getSubtotal();
        if (subtotal >= DISCOUNT_THRESHOLD) {
            Label discountBadge = new Label("🎁");
            discountBadge.setTooltip(new Tooltip("This order qualifies for $5000 discount!"));
            detailsBox.getChildren().add(discountBadge);
        }

        Button deleteButton = new Button("Delete");
        deleteButton.setStyle("-fx-background-color: #A8D47A; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 10px;");
        deleteButton.setMinSize(50, 30);
        deleteButton.setMaxSize(50, 30);
        deleteButton.setPrefSize(50, 30);
        deleteButton.setOnAction(e -> removeFromCart(item.getItemId()));

        itemBox.getChildren().addAll(detailsBox, deleteButton);
        return itemBox;
    }

    private double getSubtotal() {
        double subtotal = 0;
        for (CartItem item : cartItems) {
            subtotal += item.getPrice() * item.getQuantity();
        }
        return subtotal;
    }

    private void updateTotal() {
        double subtotal = getSubtotal();

        // Apply discount if subtotal reaches threshold
        if (subtotal >= DISCOUNT_THRESHOLD) {
            discountApplied = DISCOUNT_AMOUNT;
        } else {
            discountApplied = 0;
        }

        double taxableAmount = subtotal - discountApplied;
        double tax = taxableAmount * TAX_RATE;
        double total = taxableAmount + tax;

        // Update all labels
        if (subtotalLabel != null) {
            subtotalLabel.setText(String.format("$%.2f", subtotal));
        }
        if (discountLabel != null) {
            discountLabel.setText(String.format("-$%.2f", discountApplied));
            discountLabel.setVisible(discountApplied > 0);
        }
        if (taxLabel != null) {
            taxLabel.setText(String.format("$%.2f", tax));
        }
        if (totalLabel != null) {
            totalLabel.setText(String.format("$%.2f", total));
        }
    }

    private void setupCheckoutButton() {
        if (checkoutButton != null) {
            checkoutButton.setOnAction(event -> {
                if (cartItems.isEmpty()) {
                    AlertUtil.showWarning("Please add item to cart before checkout.");
                    return;
                }
                if (!checkStockAvailability()) {
                    return;
                }

                // Show order summary with payment options
                showPaymentOptionsDialog();
            });
        }
    }

    private void showPaymentOptionsDialog() {
        double subtotal = getSubtotal();
        double taxableAmount = subtotal - discountApplied;
        double tax = taxableAmount * TAX_RATE;
        double totalAmount = taxableAmount + tax;

        StringBuilder orderSummary = new StringBuilder("Order Summary:\n\n");
        for (CartItem item : cartItems) {
            orderSummary.append(String.format("%s - $%.2f * %d = $%.2f\n",
                    item.getName(),
                    item.getPrice(),
                    item.getQuantity(),
                    item.getPrice() * item.getQuantity()));
        }

        orderSummary.append("\n---------------------\n");
        orderSummary.append(String.format("Subtotal: $%.2f\n", subtotal));
        if (discountApplied > 0) {
            orderSummary.append(String.format("Discount: -$%.2f\n", discountApplied));
        }
        orderSummary.append(String.format("Tax (5%%): $%.2f\n", tax));
        orderSummary.append(String.format("Total: $%.2f\n", totalAmount));

        // Create custom dialog with payment options
        Dialog<ButtonType> paymentDialog = new Dialog<>();
        paymentDialog.setTitle("Payment Method");
        paymentDialog.setHeaderText("Choose Payment Method");

        ButtonType cashButton = new ButtonType("Cash", ButtonBar.ButtonData.OK_DONE);
        ButtonType kpayButton = new ButtonType("KPay", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

        paymentDialog.getDialogPane().getButtonTypes().addAll(cashButton, kpayButton, cancelButton);

        VBox content = new VBox(10);
        content.setPadding(new Insets(10));

        TextArea summaryArea = new TextArea(orderSummary.toString());
        summaryArea.setEditable(false);
        summaryArea.setWrapText(true);
        summaryArea.setPrefRowCount(15);
        summaryArea.setPrefColumnCount(40);

        Label instructionLabel = new Label("Please select your payment method:");
        instructionLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        content.getChildren().addAll(instructionLabel, summaryArea);
        paymentDialog.getDialogPane().setContent(content);

        // Handle payment selection
        paymentDialog.showAndWait().ifPresent(buttonType -> {
            if (buttonType == cashButton) {
                // Cash payment - show customer info dialog
                processCashPayment();
            } else if (buttonType == kpayButton) {
                // KPay payment - show QR code and upload screenshot
                processKPayPayment(totalAmount);
            }
        });
    }

    private boolean checkStockAvailability() {
        for (CartItem cartItem : cartItems) {
            int availableStock = getAvailableStockForItem(cartItem.getItemId());
            if (cartItem.getQuantity() > availableStock) {
                AlertUtil.showError("Stock Issue");
                return false;
            }
        }
        return true;
    }

    private void processCashPayment() {
        // Show customer info dialog for cash payment
        CustomerInfo customer = showCustomerInfoDialog();
        if (customer == null) {
            AlertUtil.showWarning("Order was cancelled by user");
            return;
        }

        // Process order with cash payment
        processOrder(customer, "Cash", null);
    }

    private void processKPayPayment(double totalAmount) {
        // Step 1: Show KPay QR code
        Dialog<ButtonType> qrDialog = new Dialog<>();
        qrDialog.setTitle("KPay Payment");
        qrDialog.setHeaderText("Scan QR Code to Pay");

        ButtonType uploadButton = new ButtonType("Upload Screenshot", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        qrDialog.getDialogPane().getButtonTypes().addAll(uploadButton, cancelButton);

        VBox qrContent = new VBox(20);
        qrContent.setPadding(new Insets(20));
        qrContent.setAlignment(Pos.CENTER);

        // QR Code Image (you need to add this image to your resources)
        ImageView qrImageView = new ImageView();
        try {
            // Load KPay QR code image - update the path to your actual image
            Image qrImage = new Image(getClass().getResourceAsStream("/org/example/smoothieshop/Images/kpay.jpg"));
            qrImageView.setImage(qrImage);
        } catch (Exception e) {
            // Fallback if image not found
            Label fallbackLabel = new Label("KPay QR Code\n\n" +
                    "Account: 09XXXXXXXXX\n" +
                    "Amount: $" + String.format("%.2f", totalAmount) + "\n" +
                    "Note: Order #" + System.currentTimeMillis());
            fallbackLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
            fallbackLabel.setAlignment(Pos.CENTER);
            qrContent.getChildren().add(fallbackLabel);
        }

        qrImageView.setFitWidth(250);
        qrImageView.setFitHeight(250);
        qrImageView.setPreserveRatio(true);

        Label amountLabel = new Label("Amount to Pay: $" + String.format("%.2f", totalAmount));
        amountLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        amountLabel.setStyle("-fx-text-fill: #2E7D32;");

        Label instructionLabel = new Label("1. Scan the QR code with KPay\n" +
                "2. Complete the payment\n" +
                "3. Take a screenshot\n" +
                "4. Upload the screenshot");
        instructionLabel.setFont(Font.font("Arial", 12));

        qrContent.getChildren().addAll(qrImageView, amountLabel, instructionLabel);
        qrDialog.getDialogPane().setContent(qrContent);

        // Show QR dialog and wait for upload
        ButtonType result = qrDialog.showAndWait().orElse(null);
        if (result == uploadButton) {
            // Upload screenshot
            uploadScreenshot(totalAmount);
        }
    }

    private void uploadScreenshot(double totalAmount) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Payment Screenshot");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        File selectedFile = fileChooser.showOpenDialog(null);
        if (selectedFile != null) {
            try {
                // Save the file path or process the image
                String screenshotPath = selectedFile.getAbsolutePath();

                // Verify payment
                Alert verifyAlert = new Alert(Alert.AlertType.CONFIRMATION);
                verifyAlert.setTitle("Payment Verification");
                verifyAlert.setHeaderText("Payment Screenshot Uploaded");
                verifyAlert.setContentText("Screenshot saved: " + selectedFile.getName() +
                        "\n\nHas the payment been verified?");

                ButtonType verifiedButton = new ButtonType("Yes, Verified", ButtonBar.ButtonData.YES);
                ButtonType notVerifiedButton = new ButtonType("No, Cancel", ButtonBar.ButtonData.NO);
                verifyAlert.getButtonTypes().setAll(verifiedButton, notVerifiedButton);

                verifyAlert.showAndWait().ifPresent(buttonType -> {
                    if (buttonType == verifiedButton) {
                        // Payment verified, show customer info dialog
                        CustomerInfo customer = showCustomerInfoDialog();
                        if (customer != null) {
                            processOrder(customer, "KPay", screenshotPath);
                        }
                    } else {
                        AlertUtil.showWarning("Payment not verified. Order cancelled.");
                    }
                });

            } catch (Exception e) {
                AlertUtil.showError("Error processing screenshot: " + e.getMessage());
            }
        } else {
            AlertUtil.showWarning("No screenshot selected. Order cancelled.");
        }
    }

    private void processOrder(CustomerInfo customer, String paymentMethod, String screenshotPath) {
        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false);

            double subtotal = getSubtotal();
            double taxableAmount = subtotal - discountApplied;
            double tax = taxableAmount * TAX_RATE;
            double totalAmount = taxableAmount + tax;

            // Save customer info
            String insertCustomerSQL = "INSERT INTO customerinformation (name, phone, address) VALUES (?, ?, ?)";
            PreparedStatement customerStmt = conn.prepareStatement(insertCustomerSQL, Statement.RETURN_GENERATED_KEYS);
            customerStmt.setString(1, customer.getName());
            customerStmt.setString(2, customer.getPhone());
            customerStmt.setString(3, customer.getAddress());
            customerStmt.executeUpdate();

            ResultSet customerKeys = customerStmt.getGeneratedKeys();
            int customerId = 0;
            if (customerKeys.next()) {
                customerId = customerKeys.getInt(1);
            }

            // Insert order with payment method and screenshot path
            String insertOrderSQL = "INSERT INTO orders (customer_id, subtotal, discount, tax, total_amount, payment_method, payment_screenshot) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement orderStmt = conn.prepareStatement(insertOrderSQL, Statement.RETURN_GENERATED_KEYS);
            orderStmt.setInt(1, customerId);
            orderStmt.setDouble(2, subtotal);
            orderStmt.setDouble(3, discountApplied);
            orderStmt.setDouble(4, tax);
            orderStmt.setDouble(5, totalAmount);
            orderStmt.setString(6, paymentMethod);
            orderStmt.setString(7, screenshotPath);
            orderStmt.executeUpdate();

            ResultSet orderKeys = orderStmt.getGeneratedKeys();
            int orderId = 0;
            if (orderKeys.next()) {
                orderId = orderKeys.getInt(1);
            }

            // Insert order items
            String insertItemSQL = "INSERT INTO order_items (order_id, item_name, quantity, price) VALUES (?, ?, ?, ?)";
            PreparedStatement itemStmt = conn.prepareStatement(insertItemSQL);
            for (CartItem item : cartItems) {
                itemStmt.setInt(1, orderId);
                itemStmt.setString(2, item.getName());
                itemStmt.setInt(3, item.getQuantity());
                itemStmt.setDouble(4, item.getPrice());
                itemStmt.executeUpdate();
            }

            // Update stock
            String updateStockSQL = "UPDATE item SET stock = stock - ? WHERE item_id = ?";
            PreparedStatement stockStmt = conn.prepareStatement(updateStockSQL);
            for (CartItem item : cartItems) {
                stockStmt.setInt(1, item.getQuantity());
                stockStmt.setInt(2, item.getItemId());
                stockStmt.executeUpdate();
                updateMenuItemStock(item.getItemId(), item.getQuantity());
            }

            conn.commit();

            // Generate receipt
            Receipt receipt = new Receipt(
                    orderId, customer.getName(), customer.getPhone(),
                    new ArrayList<>(cartItems), subtotal, discountApplied, tax, totalAmount,
                    paymentMethod
            );

            String receiptText = receipt.generateReceipt();

            // Ask if user wants to print receipt
            Alert receiptAlert = new Alert(Alert.AlertType.CONFIRMATION);
            receiptAlert.setTitle("Order Successful");
            receiptAlert.setHeaderText("Order #" + orderId + " Completed!");
            receiptAlert.setContentText("Payment Method: " + paymentMethod +
                    "\nTotal Amount: $" + String.format("%.2f", totalAmount) +
                    "\n\nDo you want to print the receipt?");

            ButtonType printButton = new ButtonType("Print Receipt");
            ButtonType closeButton = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);
            receiptAlert.getButtonTypes().setAll(printButton, closeButton);

            receiptAlert.showAndWait().ifPresent(buttonType -> {
                if (buttonType == printButton) {
                    printReceipt(receiptText);
                }
            });

            AlertUtil.showSuccess("Order Successful! Order ID: #" + orderId);

            // Clear cart
            cartItems.clear();
            discountApplied = 0;
            updateCartDisplay();
            updateTotal();
            for (MenuItemCard card : menuItemCards) {
                card.resetQuantity();
            }

        } catch (Exception e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            AlertUtil.showError("Failed to process order: " + e.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void updateMenuItemStock(int itemId, int orderedQuantity) {
        for (MenuItemCard card : menuItemCards) {
            if (card.getItemId() == itemId) {
                card.updateStockAfterOrder(orderedQuantity);
                break;
            }
        }
    }

    private CustomerInfo showCustomerInfoDialog() {
        Dialog<CustomerInfo> dialog = new Dialog<>();
        dialog.setTitle("Customer Information");
        dialog.setHeaderText("Please fill in your information");

        ButtonType submitButtonType = new ButtonType("Submit", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(submitButtonType, ButtonType.CANCEL);

        TextField nameField = new TextField();
        nameField.setPromptText("Name");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");
        TextField addressField = new TextField();
        addressField.setPromptText("Address");

        VBox vbox = new VBox(10,
                new Label("Name:"), nameField,
                new Label("Phone:"), phoneField,
                new Label("Address:"), addressField
        );
        vbox.setPadding(new Insets(10));

        dialog.getDialogPane().setContent(vbox);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == submitButtonType) {
                if (nameField.getText().isEmpty() || phoneField.getText().isEmpty()) {
                    AlertUtil.showWarning("Name and Phone are required fields!");
                    return null;
                }
                return new CustomerInfo(nameField.getText(), phoneField.getText(), addressField.getText());
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }

    private void showReceiptDialog(String receiptText) {
        Dialog<Void> receiptDialog = new Dialog<>();
        receiptDialog.setTitle("Order Receipt");
        receiptDialog.setHeaderText("Your Order Receipt - Order Successful!");

        ButtonType printButton = new ButtonType("Print", ButtonBar.ButtonData.APPLY);
        ButtonType closeButton = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);
        receiptDialog.getDialogPane().getButtonTypes().addAll(printButton, closeButton);

        TextArea receiptArea = new TextArea(receiptText);
        receiptArea.setEditable(false);
        receiptArea.setWrapText(true);
        receiptArea.setFont(Font.font("Monospaced", 12));
        receiptArea.setPrefRowCount(30);
        receiptArea.setPrefColumnCount(40);

        receiptDialog.getDialogPane().setContent(receiptArea);

        receiptDialog.setResultConverter(buttonType -> {
            if (buttonType == printButton) {
                printReceipt(receiptText);
            }
            return null;
        });

        receiptDialog.showAndWait();
    }

    private void printReceipt(String receiptText) {
        try {
            PrinterJob job = PrinterJob.createPrinterJob();
            if (job != null && job.showPrintDialog(null)) {
                Text text = new Text(receiptText);
                text.setFont(Font.font("Monospaced", 10));
                boolean success = job.printPage(text);
                if (success) {
                    job.endJob();
                    AlertUtil.showInfo("Receipt sent to printer");
                }
            }
        } catch (Exception e) {
            AlertUtil.showError("Failed to print receipt");
        }
    }

    public void GoToHomePage(MouseEvent mouseEvent) {
        // Implementation for going to home page
    }

    public void GoToBack(ActionEvent actionEvent) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/HomePage/HomePage.fxml"));
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.setMaximized(true);
        stage.show();
    }

    public static class CustomerInfo {
        private final String name;
        private final String phone;
        private final String address;

        public CustomerInfo(String name, String phone, String address) {
            this.name = name;
            this.phone = phone;
            this.address = address;
        }

        public String getName() { return name; }
        public String getPhone() { return phone; }
        public String getAddress() { return address; }
    }
}