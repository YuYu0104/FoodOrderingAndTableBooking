package org.example.smoothieshop.Admin.Item;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.smoothieshop.utils.AlertUtil;
import org.example.smoothieshop.utils.DatabaseUtil;
import org.example.smoothieshop.utils.ImageHandler;
import java.io.File;
import java.sql.*;

public class UpdateItemController {

    @FXML
    private ComboBox<String> ItemNameComboBox;
    @FXML
    private TextField ItemSource;
    @FXML
    private TextField ItemPrice;
    @FXML
    private TextField ItemStock;
    @FXML
    private TextField ItemImagePath;

    private File selectedImageFile;

    @FXML
    public void initialize() {
        loadItemNames();
        ItemNameComboBox.setOnAction(event -> loadItemData());
    }

    // Load item names into combobox
    private void loadItemNames() {
        ObservableList<String> names = FXCollections.observableArrayList();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            String query = "SELECT name FROM item ORDER BY name";
            stmt = conn.prepareStatement(query);
            rs = stmt.executeQuery();

            while (rs.next()) {
                names.add(rs.getString("name"));
            }

            ItemNameComboBox.setItems(names);
        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtil.showError("Failed to load item names: " + e.getMessage());
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
    }

    // Load selected item data
    private void loadItemData() {
        String selectedName = ItemNameComboBox.getValue();
        if (selectedName == null) return;

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            String query = "SELECT * FROM item WHERE name = ?";
            stmt = conn.prepareStatement(query);
            stmt.setString(1, selectedName);
            rs = stmt.executeQuery();

            if (rs.next()) {
                ItemSource.setText(rs.getString("source"));
                ItemPrice.setText(String.valueOf(rs.getDouble("price")));
                ItemStock.setText(rs.getString("stock"));
                ItemImagePath.setText(rs.getString("image_path"));
                selectedImageFile = null; // Reset when loading new item
            }
        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtil.showError("Failed to load item data: " + e.getMessage());
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
    }

    // Choose image button - using ImageHandler
    @FXML
    private void chooseImage(ActionEvent event) {
        File file = ImageHandler.chooseImageFile(new Stage());

        if (file != null && ImageHandler.isValidImageFile(file)) {
            selectedImageFile = file;
            ItemImagePath.setText(file.getAbsolutePath());
        } else if (file != null) {
            AlertUtil.showWarning("Please select a valid image file (PNG, JPG, JPEG, GIF)");
        }
    }

    @FXML
    void UpdateItemToDatabase(ActionEvent event) {
        String selectedName = ItemNameComboBox.getValue();
        if (selectedName == null) {
            AlertUtil.showWarning("Please select an item first!");
            return;
        }

        String source = ItemSource.getText().trim();
        String priceText = ItemPrice.getText().trim();
        String stock = ItemStock.getText().trim();
        String imagePath = ItemImagePath.getText().trim();

        // Validate inputs
        if (!validateInputs(source, priceText, stock)) {
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException e) {
            AlertUtil.showError("Invalid price format! Please enter a valid number.");
            return;
        }

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            // If new image is selected, copy it to project folder
            if (selectedImageFile != null) {
                imagePath = ImageHandler.copyImageToProject(selectedImageFile);
            }

            conn = DatabaseUtil.getConnection();
            String sql = "UPDATE item SET source=?, price=?, stock=?, image_path=? WHERE name=?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, source);
            stmt.setDouble(2, price);
            stmt.setString(3, stock);
            stmt.setString(4, imagePath);
            stmt.setString(5, selectedName);

            int rows = stmt.executeUpdate();

            if (rows > 0) {

                clearFields();
                loadItemNames(); // Refresh combobox
            } else {
                AlertUtil.showError("No item found with that name!");
            }

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Failed to update item: " + e.getMessage());
        } finally {
            DatabaseUtil.closeResources(stmt, conn);
        }
    }

    // Validate input fields
    private boolean validateInputs(String source, String price, String stock) {
        if (source.isEmpty()) {
            AlertUtil.showWarning("Please enter item source!");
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
        return true;
    }

    private void clearFields() {
        ItemNameComboBox.getSelectionModel().clearSelection();
        ItemSource.clear();
        ItemPrice.clear();
        ItemStock.clear();
        ItemImagePath.clear();
        selectedImageFile = null;
    }
}