package org.example.smoothieshop.Menu;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.io.File;

//This class is a UI container.
public class MenuItemCard extends VBox {//inherit java's vbox

    private int itemId;
    private String name;
    private double price;
    private String imagePath;
    private String source;
    private String stock;
    private int quantity = 0;

    private Label nameLabel;
    private Label priceLabel;
    private Label stockLabel;
    private ImageView imageView;
    private TextField quantityField;
    private Button minusButton;
    private Button plusButton;
    private Button addToCartButton;

    //controller needs to call methods that belong to the MenuCartController
    private MenuCartController controller;//MenuCartController =daya type//

    public MenuItemCard(int itemId, String name, double price, String imagePath, String source, String stock, MenuCartController controller) {
        this.itemId = itemId;
        this.name = name;
        this.price = price;
        this.imagePath = imagePath;
        this.source = source;
        this.stock = stock;
        this.controller = controller;

        initializeUI();//UI create
    }

    //show card
    private void initializeUI() {
        // Setup styling
        this.setSpacing(10);
        this.setPadding(new Insets(15));
        this.setStyle("-fx-border-color: #ddd; -fx-border-radius: 10; -fx-background-radius: 10; -fx-background-color: white; -fx-border-color: #A8D47A;-fx-border-width: 2;");
        this.setPrefWidth(200);
        this.setPrefHeight(320);
        this.setAlignment(Pos.TOP_CENTER);

        // Create image view
        imageView = new ImageView();
        imageView.setFitWidth(150);
        imageView.setFitHeight(120);
        imageView.setPreserveRatio(true);
        loadImage();

        // Name label
        nameLabel = new Label(name);
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        nameLabel.setWrapText(true);
        nameLabel.setMaxWidth(180);
        nameLabel.setAlignment(Pos.CENTER);
        nameLabel.setStyle("-fx-alignment: center;");

        // Price label
        priceLabel = new Label(String.format("$%.2f", price));
        priceLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        priceLabel.setStyle("-fx-text-fill: #e74c3c;");

        // Stock label
        stockLabel = new Label("Stock: " + stock);
        stockLabel.setFont(Font.font("System", 12));
        updateStockLabelStyle();

        // Quantity controls
        HBox quantityBox = createQuantityControls();

        // Add to cart button
        addToCartButton = new Button("Add to Cart");
        addToCartButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;-fx-cursor: hand;");
        addToCartButton.setOnAction(e -> addToCart());

        // Update button states based on stock
        updateButtonStates();

        // Add all components to card
        this.getChildren().addAll(imageView, nameLabel, priceLabel, stockLabel, quantityBox, addToCartButton);
    }

    //show image
    private void loadImage() {
        try {
            if (imagePath != null && !imagePath.isEmpty()) {
                File file = new File(imagePath);
                if (file.exists()) {
                    Image image = new Image(file.toURI().toString());
                    imageView.setImage(image);
                } else {
                    imageView.setImage(new Image(getClass().getResourceAsStream("/images/default-food.png")));
                }
            } else {
                imageView.setImage(new Image(getClass().getResourceAsStream("/images/default-food.png")));
            }
        } catch (Exception e) {
            e.printStackTrace();
            try {
                imageView.setImage(new Image(getClass().getResourceAsStream("/images/default-food.png")));
            } catch (Exception ex) {
                imageView.setStyle("-fx-background-color: #ecf0f1; -fx-min-width: 150; -fx-min-height: 120;");
            }
        }
    }

    //control quantity button
    private HBox createQuantityControls() {
        HBox quantityBox = new HBox(5);
        quantityBox.setAlignment(Pos.CENTER);

        minusButton = new Button("-");
        minusButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;-fx-cursor: hand;");
        minusButton.setOnAction(e -> decreaseQuantity());

        quantityField = new TextField("0");
        quantityField.setPrefWidth(40);
        quantityField.setAlignment(Pos.CENTER);

        quantityField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                quantityField.setText(oldValue);
            } else if (!newValue.isEmpty()) {
                int newQuantity = Integer.parseInt(newValue);
                if (newQuantity <= getAvailableStock()) {
                    quantity = newQuantity;
                } else {
                    quantityField.setText(String.valueOf(quantity));
                    showStockWarning();
                }
                updateButtonStates();
            }
        });

        plusButton = new Button("+");
        plusButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;-fx-cursor: hand;");
        plusButton.setOnAction(e -> increaseQuantity());

        quantityBox.getChildren().addAll(minusButton, quantityField, plusButton);
        return quantityBox;
    }

    //increase quantity
    private void increaseQuantity() {
        if (quantity < getAvailableStock()) {
            quantity++;
            quantityField.setText(String.valueOf(quantity));
        } else {
            showStockWarning();
        }
        updateButtonStates();
    }

    //decrease quantity
    private void decreaseQuantity() {
        if (quantity > 0) {
            quantity--;
            quantityField.setText(String.valueOf(quantity));
        }
        updateButtonStates();
    }

    //show button state of card
    private void updateButtonStates() {
        plusButton.setDisable(quantity >= getAvailableStock());
        minusButton.setDisable(quantity <= 0);
        addToCartButton.setDisable(quantity <= 0 || getAvailableStock() <= 0);

        if (plusButton.isDisabled()) {
            plusButton.setStyle("-fx-background-color: #bdc3c7; -fx-text-fill: #7f8c8d;-fx-cursor: hand;");
        } else {
            plusButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;-fx-cursor: hand;");
        }

        if (addToCartButton.isDisabled()) {
            addToCartButton.setStyle("-fx-background-color: #bdc3c7; -fx-text-fill: #7f8c8d;-fx-cursor: hand;");
        } else {
            addToCartButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;-fx-cursor: hand;");
        }
    }

    //show stock (and change color based on available stock)
    private void updateStockLabelStyle() {
        int availableStock = getAvailableStock();
        if (availableStock <= 0) {
            stockLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
        } else if (availableStock <= 5) {
            stockLabel.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
        } else {
            stockLabel.setStyle("-fx-text-fill: #27ae60;");
        }
    }

    //show warning when order quantity is greater than stock
    private void showStockWarning() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Insufficient Stock");
        alert.setHeaderText(null);
        alert.setContentText("Sorry, only " + getAvailableStock() + " items available in stock!");
        alert.showAndWait();
    }

    //addToCart and deliver to controller
    private void addToCart() {
        if (quantity > 0) {
            if (quantity <= getAvailableStock()) {
                CartItem cartItem = new CartItem(itemId, name, price, quantity);
                controller.addToCart(cartItem);
                resetQuantity();
            } else {
                showStockWarning();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Quantity Error");
            alert.setHeaderText(null);
            alert.setContentText("Please select quantity greater than 0");
            alert.showAndWait();
        }
    }

    //resetQuantity (after click add to cart)
    public void resetQuantity() {
        quantity = 0;
        quantityField.setText("0");
        updateButtonStates();
    }

    // Update stock after order is placed
    public void updateStockAfterOrder(int orderedQuantity) {
        try {
            int currentStock = Integer.parseInt(this.stock);
            currentStock -= orderedQuantity;
            this.stock = String.valueOf(currentStock);
            stockLabel.setText("Stock: " + this.stock);
            updateStockLabelStyle();
            updateButtonStates();
        } catch (NumberFormatException e) {
            System.err.println("Error parsing stock for item: " + name);
        }
    }

    //get available stock
    private int getAvailableStock() {
        try {
            return Integer.parseInt(stock);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // Getters
    public int getItemId() { return itemId; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getStock() { return stock; }
    public String getSource() { return source; }

    //set stocklabel
    public void setStock(String stock) {
        this.stock = stock;
        stockLabel.setText("Stock: " + stock);
        updateStockLabelStyle();
        updateButtonStates();
    }
}