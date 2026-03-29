package org.example.smoothieshop.TableBooking;


import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.control.ToggleButton;

public class TableCard extends VBox {
    private TableItem tableItem;
    private ImageView tableImageView;
    private Label nameLabel;
    private Label capacityLabel;
    private Label typeLabel;
    private ToggleButton selectButton;
    private StackPane imageContainer;

    public TableCard(TableItem tableItem) {
        this.tableItem = tableItem;
        initializeCard();
    }

    private void initializeCard() {
        this.setPrefSize(150, 180);
        this.setMaxSize(150, 180);
        this.setAlignment(Pos.TOP_CENTER);
        this.setSpacing(5);
        this.setPadding(new Insets(8));
        this.setStyle("-fx-background-color: white; -fx-background-radius: 10; " +
                "-fx-border-color: #e0e0e0; -fx-border-radius: 10; -fx-border-width: 1; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);");

        // Image container
        imageContainer = new StackPane();
        imageContainer.setPrefSize(130, 80);

        // Load table image based on type
        Image tableImage = loadTableImage(tableItem.getType());
        tableImageView = new ImageView(tableImage);
        tableImageView.setFitWidth(130);
        tableImageView.setFitHeight(80);
        tableImageView.setPreserveRatio(false);
        tableImageView.setStyle("-fx-background-radius: 8;");

        // Color overlay for table type
        Rectangle colorOverlay = new Rectangle(130, 80);
        colorOverlay.setOpacity(0.3);
        colorOverlay.setFill(Color.web(tableItem.getColor()));
        colorOverlay.setArcWidth(8);
        colorOverlay.setArcHeight(8);

        // Table name overlay
        Label tableNameOverlay = new Label(tableItem.getName());
        tableNameOverlay.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 2, 0, 0, 1);");
        tableNameOverlay.setAlignment(Pos.CENTER);

        imageContainer.getChildren().addAll(tableImageView, colorOverlay, tableNameOverlay);

        // Table info
        nameLabel = new Label("Table " + tableItem.getName());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12; -fx-text-fill: #2c3e50;");
        nameLabel.setAlignment(Pos.CENTER);

        // Capacity based on table type
        int capacity = getCapacityFromType(tableItem.getType());
        capacityLabel = new Label("Capacity: " + capacity + " people");
        capacityLabel.setStyle("-fx-font-size: 10; -fx-text-fill: #7f8c8d;");
        capacityLabel.setAlignment(Pos.CENTER);

        typeLabel = new Label(tableItem.getType());
        typeLabel.setStyle("-fx-font-size: 10; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        typeLabel.setAlignment(Pos.CENTER);

        // Select button
        selectButton = new ToggleButton("Select");
        selectButton.setPrefWidth(100);
        selectButton.setPrefHeight(25);
        selectButton.setStyle("-fx-background-color: " + tableItem.getColor() + "; " +
                "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11; " +
                "-fx-background-radius: 15; -fx-cursor: hand;");

        this.getChildren().addAll(imageContainer, nameLabel, capacityLabel, typeLabel, selectButton);
    }

    private Image loadTableImage(String tableType) {
        String imagePath = "";
        switch (tableType.toLowerCase()) {
            case "vip":
                imagePath = "/org/example/smoothieshop/Images/vip_table.jpg";
                break;
            case "family":
                imagePath = "/org/example/smoothieshop/Images/family_table.jpg";
                break;
            case "couple":
                imagePath = "/org/example/smoothieshop/Images/couple_table.jpg";
                break;
            default:
                imagePath = "/org/example/smoothieshop/Images/standard_table.jpg";
        }

        try {
            return new Image(getClass().getResourceAsStream(imagePath));
        } catch (Exception e) {
            // Create a placeholder colored rectangle
            return null;
        }
    }

    private int getCapacityFromType(String type) {
        switch (type.toLowerCase()) {
            case "vip": return 6;
            case "family": return 8;
            case "couple": return 2;
            case "standard": return 4;
            default: return 4;
        }
    }

    public TableItem getTableItem() {
        return tableItem;
    }

    public ToggleButton getSelectButton() {
        return selectButton;
    }

    public void setBooked(boolean isBooked) {
        if (isBooked) {
            selectButton.setDisable(true);
            selectButton.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; " +
                    "-fx-font-weight: bold; -fx-font-size: 11; " +
                    "-fx-background-radius: 15; -fx-opacity: 0.5;");
            this.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 10; " +
                    "-fx-border-color: #bdc3c7; -fx-border-radius: 10; -fx-border-width: 1; " +
                    "-fx-effect: none; -fx-opacity: 0.7;");
        } else {
            selectButton.setDisable(false);
            selectButton.setStyle("-fx-background-color: " + tableItem.getColor() + "; " +
                    "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11; " +
                    "-fx-background-radius: 15;");
            this.setStyle("-fx-background-color: white; -fx-background-radius: 10; " +
                    "-fx-border-color: #e0e0e0; -fx-border-radius: 10; -fx-border-width: 1; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);");
        }
    }
}