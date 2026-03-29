package org.example.smoothieshop.Admin.Item;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import org.example.smoothieshop.utils.AlertUtil;
import org.example.smoothieshop.utils.DatabaseUtil;
import org.example.smoothieshop.utils.ImageHandler;

import java.io.File;
import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

public class CRUDItemController implements Initializable {

    // Table Components
    @FXML private TableView<Item> itemTable;
    @FXML private TableColumn<Item, Integer> colId;
    @FXML private TableColumn<Item, String> colSource;
    @FXML private TableColumn<Item, String> colName;
    @FXML private TableColumn<Item, Double> colPrice;
    @FXML private TableColumn<Item, String> colStock;
    @FXML private TableColumn<Item, String> colImagePath;

    // Form Components
    @FXML private TextField txtItemId;
    @FXML private TextField txtSource;
    @FXML private TextField txtName;
    @FXML private TextField txtPrice;
    @FXML private TextField txtStock;
    @FXML private TextField txtImagePath;
    @FXML private ImageView imgPreview;

    // Buttons
    @FXML private Button btnChooseImage;
    @FXML private Button btnAdd;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;
    @FXML private Button btnClear;

    // Search Components
    @FXML private TextField txtSearch;
    @FXML private Button btnSearch;

    // Data
    private ObservableList<Item> itemList = FXCollections.observableArrayList();
    private FilteredList<Item> filteredList;
    private Item selectedItem = null;
    private File selectedImageFile = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        setupButtonActions();
        setupTableSelection();
        setupSearch();
        loadItems();
        setupStockColumnStyle();
    }

    private void setupTableColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colSource.setCellValueFactory(new PropertyValueFactory<>("source"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colImagePath.setCellValueFactory(new PropertyValueFactory<>("imagePath"));
    }

    private void setupStockColumnStyle() {
        colStock.setCellFactory(column -> new TableCell<Item, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);

                    try {
                        int stockValue = Integer.parseInt(item);

                        // Apply color based on stock level
                        if (stockValue < 10) {
                            setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                        } else if (stockValue < 25) {
                            setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
                        } else {
                            setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                        }
                    } catch (NumberFormatException e) {
                        setStyle("");
                    }
                }
            }
        });
    }

    private void setupButtonActions() {
        btnAdd.setOnAction(event -> addItem());
        btnUpdate.setOnAction(event -> updateItem());
        btnDelete.setOnAction(event -> deleteItem());
        btnClear.setOnAction(event -> clearForm());
    }

    private void setupTableSelection() {
        itemTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedItem = newSelection;
                loadItemToForm(newSelection);
                btnAdd.setDisable(true);
                btnUpdate.setDisable(false);
            }
        });
    }

    private void setupSearch() {
        filteredList = new FilteredList<>(itemList, p -> true);
        itemTable.setItems(filteredList);

        txtSearch.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredList.setPredicate(item -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String lowerCaseFilter = newValue.toLowerCase();
                return item.getName().toLowerCase().contains(lowerCaseFilter);
            });
        });

        btnSearch.setOnAction(event -> {
            String searchText = txtSearch.getText();
            if (!searchText.isEmpty()) {
                filteredList.setPredicate(item ->
                        item.getName().toLowerCase().contains(searchText.toLowerCase()));
            } else {
                filteredList.setPredicate(item -> true);
            }
        });
    }

    @FXML
    private void chooseImage() {
        File file = ImageHandler.chooseImageFile(new Stage());

        if (file != null && ImageHandler.isValidImageFile(file)) {
            selectedImageFile = file;
            txtImagePath.setText(file.getAbsolutePath());
            loadImagePreview(file);
        } else if (file != null) {
            AlertUtil.showWarning("Please select a valid image file (PNG, JPG, JPEG, GIF)");
        }
    }

    private void loadImagePreview(File imageFile) {
        try {
            Image image = new Image(imageFile.toURI().toString());
            imgPreview.setImage(image);
        } catch (Exception e) {
            imgPreview.setImage(null);
        }
    }

    private void loadItems() {
        itemList.clear();
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM item ORDER BY item_id")) {

            while (rs.next()) {
                itemList.add(new Item(
                        rs.getInt("item_id"),
                        rs.getString("source"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getString("stock"),
                        rs.getString("image_path")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Error loading items: " + e.getMessage());
        }
    }

    private void addItem() {
        if (!validateForm()) return;

        try (Connection conn = DatabaseUtil.getConnection()) {
            // Copy image to project folder
            String imagePath = ImageHandler.copyImageToProject(selectedImageFile);

            String sql = "INSERT INTO item (source, name, price, stock, image_path) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            stmt.setString(1, txtSource.getText());
            stmt.setString(2, txtName.getText());
            stmt.setDouble(3, Double.parseDouble(txtPrice.getText()));
            stmt.setString(4, txtStock.getText());
            stmt.setString(5, imagePath);

            int rows = stmt.executeUpdate();

            if (rows > 0) {
                // Get generated ID
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    txtItemId.setText(String.valueOf(rs.getInt(1)));
                }

                AlertUtil.showSuccess("Item added successfully!");
                loadItems();
                clearForm();
            }

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Error adding item: " + e.getMessage());
        }
    }

    private void updateItem() {
        if (selectedItem == null) {
            AlertUtil.showWarning("Please select an item to update!");
            return;
        }

        if (!validateForm()) return;

        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql;
            PreparedStatement stmt;

            // If new image is selected
            if (selectedImageFile != null) {
                String imagePath = ImageHandler.copyImageToProject(selectedImageFile);
                sql = "UPDATE item SET source=?, name=?, price=?, stock=?, image_path=? WHERE item_id=?";
                stmt = conn.prepareStatement(sql);
                stmt.setString(1, txtSource.getText());
                stmt.setString(2, txtName.getText());
                stmt.setDouble(3, Double.parseDouble(txtPrice.getText()));
                stmt.setString(4, txtStock.getText());
                stmt.setString(5, imagePath);
                stmt.setInt(6, selectedItem.getId());
            } else {
                // Keep existing image
                sql = "UPDATE item SET source=?, name=?, price=?, stock=? WHERE item_id=?";
                stmt = conn.prepareStatement(sql);
                stmt.setString(1, txtSource.getText());
                stmt.setString(2, txtName.getText());
                stmt.setDouble(3, Double.parseDouble(txtPrice.getText()));
                stmt.setString(4, txtStock.getText());
                stmt.setInt(5, selectedItem.getId());
            }

            int rows = stmt.executeUpdate();

            if (rows > 0) {
                AlertUtil.showSuccess("Item updated successfully!");
                loadItems();
                clearForm();
                selectedItem = null;
            }

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Error updating item: " + e.getMessage());
        }
    }

    private void deleteItem() {
        if (selectedItem == null) {
            AlertUtil.showWarning("Please select an item to delete!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Item");
        confirm.setContentText("Are you sure you want to delete: " + selectedItem.getName() + "?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try (Connection conn = DatabaseUtil.getConnection()) {
                    String sql = "DELETE FROM item WHERE item_id=?";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setInt(1, selectedItem.getId());

                    int rows = stmt.executeUpdate();

                    if (rows > 0) {
                        AlertUtil.showSuccess("Item deleted successfully!");
                        loadItems();
                        clearForm();
                        selectedItem = null;

                        // Reset IDs after deletion
                        resetItemIds();
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                    AlertUtil.showError("Error deleting item: " + e.getMessage());
                }
            }
        });
    }

    private void resetItemIds() {
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement()) {

            String[] sqlStatements = {
                    "SET @count = 0",
                    "UPDATE item SET item_id = @count:=@count+1 ORDER BY item_id",
                    "ALTER TABLE item AUTO_INCREMENT = 1"
            };

            for (String sql : sqlStatements) {
                stmt.execute(sql);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void clearForm() {
        txtItemId.clear();
        txtSource.clear();
        txtName.clear();
        txtPrice.clear();
        txtStock.clear();
        txtImagePath.clear();
        imgPreview.setImage(null);
        txtSearch.clear();
        selectedImageFile = null;
        itemTable.getSelectionModel().clearSelection();
        selectedItem = null;
        btnAdd.setDisable(false);
        btnUpdate.setDisable(true);

        // Reset search filter
        if (filteredList != null) {
            filteredList.setPredicate(item -> true);
        }
    }

    private void loadItemToForm(Item item) {
        txtItemId.setText(String.valueOf(item.getId()));
        txtSource.setText(item.getSource());
        txtName.setText(item.getName());
        txtPrice.setText(String.valueOf(item.getPrice()));
        txtStock.setText(item.getStock());
        txtImagePath.setText(item.getImagePath());

        // Load image preview
        try {
            File imageFile = new File(item.getImagePath());
            if (imageFile.exists()) {
                loadImagePreview(imageFile);
            }
        } catch (Exception e) {
            imgPreview.setImage(null);
        }

        selectedImageFile = null; // Reset selected image
    }

    private boolean validateForm() {
        // Basic validation
        if (txtSource.getText().isEmpty()) {
            AlertUtil.showWarning("Please enter item source!");
            return false;
        }
        if (txtName.getText().isEmpty()) {
            AlertUtil.showWarning("Please enter item name!");
            return false;
        }
        if (txtPrice.getText().isEmpty()) {
            AlertUtil.showWarning("Please enter item price!");
            return false;
        }
        if (txtStock.getText().isEmpty()) {
            AlertUtil.showWarning("Please enter item stock!");
            return false;
        }

        // Price validation
        try {
            double price = Double.parseDouble(txtPrice.getText());
            if (price <= 0) {
                AlertUtil.showWarning("Price must be greater than 0!");
                return false;
            }
        } catch (NumberFormatException e) {
            AlertUtil.showWarning("Price must be a valid number!");
            return false;
        }

        // Stock validation
        try {
            int stock = Integer.parseInt(txtStock.getText());
            if (stock < 0) {
                AlertUtil.showWarning("Stock cannot be negative!");
                return false;
            }
        } catch (NumberFormatException e) {
            AlertUtil.showWarning("Stock must be a valid number!");
            return false;
        }

        // For new items, image is required
        if (selectedItem == null && selectedImageFile == null) {
            AlertUtil.showWarning("Please select an image!");
            return false;
        }

        return true;
    }
}