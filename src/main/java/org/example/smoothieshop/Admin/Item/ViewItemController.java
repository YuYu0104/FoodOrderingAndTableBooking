package org.example.smoothieshop.Admin.Item;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;
import org.example.smoothieshop.utils.AlertUtil;
import org.example.smoothieshop.utils.DatabaseUtil;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class ViewItemController {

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

    private ObservableList<Item> itemList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colSource.setCellValueFactory(new PropertyValueFactory<>("source"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        // Set up custom cell factory for stock column
        setupStockColumn();
        loadItemsFromDatabase();
    }

    private void setupStockColumn() {
        colStock.setCellFactory(new Callback<TableColumn<Item, String>, TableCell<Item, String>>() {
            @Override
            public TableCell<Item, String> call(TableColumn<Item, String> param) {
                return new TableCell<Item, String>() {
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
                                    // Red for low stock (less than 10)
                                    setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                                } else if (stockValue < 25) {
                                    // Orange for medium stock (10-24)
                                    setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
                                } else {
                                    // Green for good stock (25 and above)
                                    setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                                }
                            } catch (NumberFormatException e) {
                                // If stock is not a number, use default styling
                                setStyle("");
                            }
                        }
                    }
                };
            }
        });
    }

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
            AlertUtil.showError("Failed to load items");
        }
    }



}