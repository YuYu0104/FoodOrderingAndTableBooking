package org.example.smoothieshop.Admin.Item;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.smoothieshop.utils.AlertUtil;
import org.example.smoothieshop.utils.DatabaseUtil;
import org.example.smoothieshop.utils.ImageHandler;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class AddNewItemController {

    @FXML
    private TextField ItemName;
    @FXML
    private TextField ItemPrice;
    @FXML
    private TextField ItemSource;
    @FXML
    private TextField ItemStock;
    @FXML
    private TextField imagePathField;

    private File selectedImageFile;

    // Choose Image Button - using ImageHandler
    @FXML
    private void chooseImage(ActionEvent event) {
        File file = ImageHandler.chooseImageFile(new Stage());

        if (file != null && ImageHandler.isValidImageFile(file)) {
            selectedImageFile = file;
            imagePathField.setText(file.getAbsolutePath());
        } else if (file != null) {
            AlertUtil.showWarning("Please select a valid image file (PNG, JPG, JPEG, GIF)");
        }
    }

    //Check input and insert into database
    @FXML
    private void AddItemToDatabase(ActionEvent event) {
        // Get values from text fields
        String itemSource = ItemSource.getText().trim();
        String itemName = ItemName.getText().trim();
        String itemPrice = ItemPrice.getText().trim();
        String itemStock = ItemStock.getText().trim();

        // Validate inputs
        if (!validateInputs(itemSource, itemName, itemPrice, itemStock)) {
            return;
        }

        double price;
        try {
            price = Double.parseDouble(itemPrice);
        } catch (NumberFormatException e) {
            AlertUtil.showError("Invalid price format! Please enter a valid number.");
            return;
        }

        try {
            // Copy image to project folder using ImageHandler
            String imagePath = ImageHandler.copyImageToProject(selectedImageFile);

            // Insert into database
            try (Connection conn = DatabaseUtil.getConnection()) {
                String sql = "INSERT INTO item (source, name, price, stock, image_path) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, itemSource);
                stmt.setString(2, itemName);
                stmt.setDouble(3, price);
                stmt.setString(4, itemStock);
                stmt.setString(5, imagePath);

                int rows = stmt.executeUpdate();
                if (rows > 0) {

                    clearFields();
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Failed to add item: " + e.getMessage());
        }
    }

    // Validate all input fields
    private boolean validateInputs(String source, String name, String price, String stock) {
        if (source.isEmpty()) {
            AlertUtil.showWarning("Please enter item source!");
            return false;
        }
        if (name.isEmpty()) {
            AlertUtil.showWarning("Please enter item name!");
            return false;
        }
        if (price.isEmpty()) {
            AlertUtil.showWarning("Please enter item price!");
            return false;
        }
        if (stock.isEmpty()) {
            AlertUtil.showWarning("Please enter item stock!");
            return false;
        }
        if (selectedImageFile == null) {
            AlertUtil.showWarning("Please select an image!");
            return false;
        }
        return true;
    }

    // Clear all text fields
    private void clearFields() {
        ItemSource.clear();
        ItemName.clear();
        ItemPrice.clear();
        ItemStock.clear();
        imagePathField.clear();
        selectedImageFile = null;
    }
}