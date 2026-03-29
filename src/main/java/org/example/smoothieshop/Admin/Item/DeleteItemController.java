package org.example.smoothieshop.Admin.Item;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import org.example.smoothieshop.utils.AlertUtil;
import org.example.smoothieshop.utils.DatabaseUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class DeleteItemController {

    @FXML
    private TableView<Item> itemTable;
    @FXML
    private TableColumn<Item, Integer> colId;
    @FXML
    private TableColumn<Item, String> colSource;
    @FXML
    private TableColumn<Item, String> colName;
    @FXML
    private TableColumn<Item, Double> colPrice;
    @FXML
    private TableColumn<Item, String> colStock;
    @FXML
    private TableColumn<Item, String> colImagePath;
    @FXML
    private TableColumn<Item, Void> colAction; // new column for delete button

    private ObservableList<Item> itemList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Bind columns to Item fields
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colSource.setCellValueFactory(new PropertyValueFactory<>("source"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colImagePath.setCellValueFactory(new PropertyValueFactory<>("imagePath"));

        addDeleteButtonToTable();
        loadItemsFromDatabase();
    }

    //get data and show table
    private void loadItemsFromDatabase() {
        itemList.clear();
        try {
            Connection conn = DatabaseUtil.getConnection();

            String sql = "SELECT * FROM item ORDER BY item_id";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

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

            itemTable.setItems(itemList);
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Failed to Load items");
        }
    }

    private void addDeleteButtonToTable() {
        colAction.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button("Delete");

            {
                deleteBtn.setStyle("-fx-background-color: #A8D47A; -fx-text-fill: white; -fx-background-radius: 5;-fx-cursor:hand");
                deleteBtn.setOnAction(event -> {
                    Item item = getTableView().getItems().get(getIndex());
                    deleteItem(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);//not show button
                } else {
                    HBox box = new HBox(deleteBtn);
                    box.setStyle("-fx-alignment: CENTER;");
                    setGraphic(box);
                }
            }
        });
    }

    private void deleteItem(Item item) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText(null);
        confirm.setContentText("Are you sure you want to delete item: " + item.getName() + "?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    Connection conn = DatabaseUtil.getConnection();
                    // Delete selected item
                    String sql = "DELETE FROM item WHERE item_id = ?";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setInt(1, item.getId());
                    stmt.executeUpdate();

                    conn.close();

                    // Reorder IDs after delete
                    resetItemIds();

                    // Reload updated list
                    loadItemsFromDatabase();



                } catch (Exception e) {
                    e.printStackTrace();
                    AlertUtil.showError("Failed to delete item");
                }
            }
        });
    }

    // Method to reorder item IDs
    private void resetItemIds() {
        try {
            Connection conn = DatabaseUtil.getConnection();

            // Execute SQL statements to renumber IDs
            String[] sqlStatements = {
                    "SET @count = 0",
                    "UPDATE item SET item_id = @count:=@count+1 ORDER BY item_id",
                    "ALTER TABLE item AUTO_INCREMENT = 1"
            };

            Statement stmt = conn.createStatement();
            for (String sql : sqlStatements) {
                stmt.execute(sql);
            }

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}