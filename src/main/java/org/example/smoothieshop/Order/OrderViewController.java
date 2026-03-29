package org.example.smoothieshop.Order;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.sql.*;
import java.text.SimpleDateFormat;
import org.example.smoothieshop.Customer.CustomerOrder;
import org.example.smoothieshop.utils.AlertUtil;
import org.example.smoothieshop.utils.DatabaseUtil;

public class OrderViewController {

    @FXML private TableView<CustomerOrder> orderTable;
    @FXML private TableColumn<CustomerOrder, String> customerNameCol;
    @FXML private TableColumn<CustomerOrder, Void> paymentPhotoCol;
    @FXML private TableColumn<CustomerOrder, Void> actionCol;
    @FXML private TableColumn<CustomerOrder, Boolean> selectCol;

    @FXML private Button deleteSelectedButton;

    private ObservableList<CustomerOrder> orderList = FXCollections.observableArrayList();
    private int loggedInEmployeeId;

    @FXML
    public void initialize() {
        // Only bind customer name to table
        customerNameCol.setCellValueFactory(data -> data.getValue().nameProperty());

        // Set table properties for better scrolling
        orderTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        loadOrders();
        addButtonToTable();
        addCheckBoxToTable();
        addPaymentPhotoButtonToTable();
        deleteSelectedButton.setOnAction(event -> deleteSelectedOrders());
    }

    // Modified loadOrders to include all data but only show name in table
    private void loadOrders() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = """
                    SELECT c.customer_id, c.name, c.phone, c.address,
                           o.order_id, o.total_amount, o.order_date,
                           o.payment_screenshot
                    FROM customerinformation c
                    JOIN orders o ON c.customer_id = o.customer_id
                    ORDER BY o.order_date DESC
                    """;

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            orderList.clear();

            while (rs.next()) {
                int customerId = rs.getInt("customer_id");
                int orderId = rs.getInt("order_id");
                String name = rs.getString("name");
                String phone = rs.getString("phone");
                String address = rs.getString("address");
                double total = rs.getDouble("total_amount");
                String paymentScreenshot = rs.getString("payment_screenshot");

                Timestamp orderDate = rs.getTimestamp("order_date");
                String formattedDate =
                        new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(orderDate);

                CustomerOrder order = new CustomerOrder(
                        customerId, orderId, name, phone, address, total,
                        formattedDate, loggedInEmployeeId
                );

                // Set payment screenshot path if exists
                if (paymentScreenshot != null && !paymentScreenshot.isEmpty()) {
                    order.setPaymentScreenshot(paymentScreenshot);
                }

                orderList.add(order);
            }

            orderTable.setItems(orderList);

        } catch (Exception e) {
            AlertUtil.showError("Failed to load orders:"+e.getMessage());
            e.printStackTrace();
        }
    }

    // Add checkbox column
    private void addCheckBoxToTable() {
        selectCol.setCellFactory(param -> new TableCell<>() {
            private final CheckBox checkBox = new CheckBox();

            {
                checkBox.setOnAction(event -> {
                    if (getIndex() < getTableView().getItems().size()) {
                        CustomerOrder order = getTableView().getItems().get(getIndex());
                        order.setSelected(checkBox.isSelected());
                    }
                });
            }

            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    CustomerOrder order = getTableView().getItems().get(getIndex());
                    checkBox.setSelected(order.isSelected());

                    HBox box = new HBox(checkBox);
                    box.setAlignment(Pos.CENTER);
                    setGraphic(box);
                }
            }
        });
    }

    // Add "View Payment Photo" button column
    private void addPaymentPhotoButtonToTable() {
        paymentPhotoCol.setCellFactory(param -> new TableCell<>() {
            private final Button viewPhotoBtn = new Button();

            {
                viewPhotoBtn.setOnAction(event -> {
                    CustomerOrder order = getTableView().getItems().get(getIndex());
                    if (order != null && order.getPaymentScreenshot() != null &&
                            !order.getPaymentScreenshot().isEmpty()) {
                        showPaymentPhoto(order.getPaymentScreenshot(), order.getOrderId());
                    } else {
                        AlertUtil.showInfo("No payment screenshot available for order #" + order.getOrderId());
                    }
                });

                viewPhotoBtn.setStyle(
                        "-fx-background-radius: 5; -fx-cursor: hand; -fx-padding: 5 10;"
                );
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    CustomerOrder order = getTableView().getItems().get(getIndex());
                    if (order != null && order.getPaymentScreenshot() != null &&
                            !order.getPaymentScreenshot().isEmpty()) {
                        viewPhotoBtn.setText("View Payment");
                        viewPhotoBtn.setStyle(
                                "-fx-background-color: #4CAF50; -fx-text-fill: white; " +
                                        "-fx-background-radius: 5; -fx-cursor: hand; -fx-padding: 5 10;"
                        );
                        viewPhotoBtn.setDisable(false);
                    } else {
                        viewPhotoBtn.setText("No Payment");
                        viewPhotoBtn.setStyle(
                                "-fx-background-color: #cccccc; -fx-text-fill: #666666; " +
                                        "-fx-background-radius: 5; -fx-padding: 5 10;"
                        );
                        viewPhotoBtn.setDisable(true);
                    }

                    HBox box = new HBox(viewPhotoBtn);
                    box.setAlignment(Pos.CENTER);
                    setGraphic(box);
                }
            }
        });
    }

    // Method to show payment photo in a new window
    private void showPaymentPhoto(String screenshotPath, int orderId) {
        try {
            Stage photoStage = new Stage();
            photoStage.initModality(Modality.APPLICATION_MODAL);
            photoStage.setTitle("Payment Screenshot - Order #" + orderId);

            VBox root = new VBox(10);
            root.setPadding(new javafx.geometry.Insets(15));
            root.setStyle("-fx-background-color: #f8f9fa;");

            Label titleLabel = new Label("Payment Screenshot for Order #" + orderId);
            titleLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

            ImageView imageView = new ImageView();

            try {
                // Try to load image from file path
                Image image = new Image("file:" + screenshotPath);
                imageView.setImage(image);
                imageView.setPreserveRatio(true);
                imageView.setFitWidth(500);
                imageView.setFitHeight(350);
            } catch (Exception e) {
                // If file path doesn't work, try to load from database
                try (Connection conn = DatabaseUtil.getConnection()) {
                    String sql = "SELECT payment_screenshot FROM orders WHERE order_id = ?";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setInt(1, orderId);
                    ResultSet rs = stmt.executeQuery();

                    if (rs.next()) {
                        String path = rs.getString("payment_screenshot");
                        if (path != null && !path.isEmpty()) {
                            Image image = new Image("file:" + path);
                            imageView.setImage(image);
                            imageView.setPreserveRatio(true);
                            imageView.setFitWidth(500);
                            imageView.setFitHeight(350);
                        } else {
                            Label errorLabel = new Label("No payment screenshot found");
                            errorLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12px;");
                            root.getChildren().add(errorLabel);
                        }
                    }
                } catch (SQLException ex) {
                    Label errorLabel = new Label("Error loading image: " + ex.getMessage());
                    errorLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12px;");
                    root.getChildren().add(errorLabel);
                }
            }

            Button closeButton = new Button("Close");
            closeButton.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-padding: 8 20;");
            closeButton.setOnAction(e -> photoStage.close());

            root.getChildren().addAll(titleLabel, imageView, closeButton);
            root.setAlignment(Pos.CENTER);

            Scene scene = new Scene(root, 550, 450);
            photoStage.setScene(scene);
            photoStage.show();

        } catch (Exception e) {
            AlertUtil.showError("Error displaying payment screenshot: " + e.getMessage());
        }
    }

    // Modified "View Order" button to show detailed information
    private void addButtonToTable() {
        actionCol.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button("View Detail");

            {
                btn.setOnAction(event -> {
                    CustomerOrder order = getTableView().getItems().get(getIndex());
                    showOrderDetail(order);
                });

                btn.setStyle(
                        "-fx-background-color:  #A8D47A; -fx-text-fill: white; " +
                                "-fx-background-radius: 5; -fx-cursor: hand; -fx-padding: 5 15;"
                );
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox box = new HBox(btn);
                    box.setAlignment(Pos.CENTER);
                    setGraphic(box);
                }
            }
        });
    }

    // New method to show order details in a popup window
    private void showOrderDetail(CustomerOrder order) {
        try {
            Stage detailStage = new Stage();
            detailStage.initModality(Modality.APPLICATION_MODAL);
            detailStage.setTitle("Order Details - #" + order.getOrderId());

            VBox root = new VBox(10);
            root.setPadding(new javafx.geometry.Insets(15));
            root.setStyle("-fx-background-color: #f8f9fa;");

            // Title
            Label titleLabel = new Label("Order Details");
            titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

            // Create a GridPane for organized layout
            javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
            grid.setVgap(8);
            grid.setHgap(15);
            grid.setPadding(new javafx.geometry.Insets(10, 0, 10, 0));

            // Order ID
            addDetailRow(grid, 0, "Order ID:", String.valueOf(order.getOrderId()));

            // Customer Name
            addDetailRow(grid, 1, "Customer Name:", order.getName());

            // Phone
            addDetailRow(grid, 2, "Phone:", order.getPhone());

            // Address
            addDetailRow(grid, 3, "Address:", order.getAddress());

            // Order Date
            addDetailRow(grid, 4, "Order Date:", order.getOrderDate());

            // Total Amount
            addDetailRow(grid, 5, "Total Amount:", String.format("$%.2f", order.getTotal()));

            // Add a separator
            Separator separator = new Separator();
            separator.setPadding(new javafx.geometry.Insets(5, 0, 5, 0));

            // Close button
            Button closeButton = new Button("Close");
            closeButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 8 25;");
            closeButton.setOnAction(e -> detailStage.close());

            // Add all components to root
            root.getChildren().addAll(titleLabel, new Separator(), grid, separator, closeButton);
            root.setAlignment(Pos.TOP_CENTER);

            Scene scene = new Scene(root, 400, 320); // Reduced height
            detailStage.setScene(scene);
            detailStage.show();

        } catch (Exception e) {
            AlertUtil.showError("Error showing order details: " + e.getMessage());
        }
    }

    // Helper method to add detail rows
    private void addDetailRow(javafx.scene.layout.GridPane grid, int row, String labelText, String valueText) {
        Label label = new Label(labelText);
        label.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #34495e;");

        Label value = new Label(valueText);
        value.setStyle("-fx-font-size: 12px; -fx-text-fill: #2c3e50;");
        value.setWrapText(true);

        grid.add(label, 0, row);
        grid.add(value, 1, row);
    }

    // ============ DELETE SELECTED ORDERS ============ //
    private void deleteSelectedOrders() {
        ObservableList<CustomerOrder> selectedOrders =
                orderList.filtered(CustomerOrder::isSelected);

        if (selectedOrders.isEmpty()) {
            AlertUtil.showWarning("Please select orders first");
            return;
        }

        // Confirm before deleting
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Orders");
        alert.setHeaderText("Confirm Selected Orders");
        alert.setContentText("Are you sure you want to confirm " + selectedOrders.size() + " order(s)?\n" +
                "This will archive and remove them from the pending list.");

        if (alert.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            boolean success = moveToOrderDetailAndDelete(selectedOrders);

            if (success) {
                AlertUtil.showSuccess("Successfully confirmed " + selectedOrders.size() + " order(s)");
                loadOrders();
            } else {
                AlertUtil.showError("Failed to confirm orders.");
            }

        } catch (Exception e) {
            AlertUtil.showError("Failed to confirm: " + e.getMessage());
        }
    }

    // Move, archive and delete
    private boolean moveToOrderDetailAndDelete(ObservableList<CustomerOrder> selectedOrders) {
        Connection conn = null;

        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false);

            boolean allSuccess = true;
            StringBuilder errors = new StringBuilder();

            for (CustomerOrder order : selectedOrders) {

                if (!isOrderExists(conn, order.getOrderId())) {
                    errors.append("Order ID ").append(order.getOrderId()).append(" not found.\n");
                    allSuccess = false;
                    continue;
                }

                if (!archiveOrderToDetail(conn, order)) {
                    errors.append("Failed to archive order ID ").append(order.getOrderId()).append("\n");
                    allSuccess = false;
                    continue;
                }

                archiveOrderItems(conn, order.getOrderId());
                deleteOrderItems(conn, order.getOrderId());
                deleteOrder(conn, order.getOrderId());
            }

            if (allSuccess) {
                conn.commit();
                return true;
            } else {
                conn.rollback();
                AlertUtil.showError(errors.toString());
                return false;
            }

        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (Exception ignored) {}
            AlertUtil.showError("Database error: " + e.getMessage());
            return false;

        } finally {
            try { if (conn != null) conn.close(); } catch (Exception ignored) {}
        }
    }

    // === EXISTING DATABASE HELPER FUNCTIONS === //
    private boolean isOrderExists(Connection conn, int orderId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders WHERE order_id=?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, orderId);
        ResultSet rs = stmt.executeQuery();
        return rs.next() && rs.getInt(1) > 0;
    }

    private boolean archiveOrderToDetail(Connection conn, CustomerOrder order) throws SQLException {
        String selectSql = """
                SELECT o.*, c.name, c.phone, c.address, o.payment_screenshot
                FROM orders o
                JOIN customerinformation c ON o.customer_id = c.customer_id
                WHERE o.order_id = ?
                """;

        PreparedStatement stmt = conn.prepareStatement(selectSql);
        stmt.setInt(1, order.getOrderId());
        ResultSet rs = stmt.executeQuery();

        if (!rs.next()) return false;

        String formattedDate =
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                        .format(rs.getTimestamp("order_date"));

        String insertSql = """
                INSERT INTO order_detail
                (customer_id, order_id, customer_name, phone, address,
                 total_amount, order_date, emp_id, payment_screenshot)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        PreparedStatement insertStmt = conn.prepareStatement(insertSql);
        insertStmt.setInt(1, rs.getInt("customer_id"));
        insertStmt.setInt(2, rs.getInt("order_id"));
        insertStmt.setString(3, rs.getString("name"));
        insertStmt.setString(4, rs.getString("phone"));
        insertStmt.setString(5, rs.getString("address"));
        insertStmt.setDouble(6, rs.getDouble("total_amount"));
        insertStmt.setString(7, formattedDate);
        insertStmt.setInt(8, loggedInEmployeeId);
        insertStmt.setString(9, rs.getString("payment_screenshot"));

        return insertStmt.executeUpdate() > 0;
    }

    private boolean archiveOrderItems(Connection conn, int orderId) throws SQLException {
        String sql = """
                INSERT INTO order_detail_items (order_id, item_name, quantity, price, emp_id)
                SELECT order_id, item_name, quantity, price, ?
                FROM order_items
                WHERE order_id=?
                """;

        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, loggedInEmployeeId);
        stmt.setInt(2, orderId);
        stmt.executeUpdate();
        return true;
    }

    private boolean deleteOrderItems(Connection conn, int orderId) throws SQLException {
        PreparedStatement stmt =
                conn.prepareStatement("DELETE FROM order_items WHERE order_id=?");
        stmt.setInt(1, orderId);
        stmt.executeUpdate();
        return true;
    }

    private boolean deleteOrder(Connection conn, int orderId) throws SQLException {
        PreparedStatement stmt =
                conn.prepareStatement("DELETE FROM orders WHERE order_id=?");
        stmt.setInt(1, orderId);
        return stmt.executeUpdate() > 0;
    }
}