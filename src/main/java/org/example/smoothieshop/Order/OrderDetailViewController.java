package org.example.smoothieshop.Order;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import org.example.smoothieshop.Customer.CustomerOrder;
import org.example.smoothieshop.utils.AlertUtil;
import org.example.smoothieshop.utils.DatabaseUtil;
import org.example.smoothieshop.utils.OrderDetailService;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class OrderDetailViewController {

    @FXML
    private TableView<CustomerOrder> orderTable;
    @FXML
    private TableColumn<CustomerOrder, String> customerNameCol;
    @FXML
    private TableColumn<CustomerOrder, String> phoneCol;
    @FXML
    private TableColumn<CustomerOrder, String> addressCol;
    @FXML
    private TableColumn<CustomerOrder, Integer> orderIdCol;
    @FXML
    private TableColumn<CustomerOrder, String> orderDateCol;
    @FXML
    private TableColumn<CustomerOrder, Integer> empIdCol;
    @FXML
    private TableColumn<CustomerOrder, Void> actionCol;

    private ObservableList<CustomerOrder> orderList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTableColumns();
        loadOrders();
        addButtonToTable();
    }

    private void setupTableColumns() {
        customerNameCol.setCellValueFactory(data -> data.getValue().nameProperty());
        phoneCol.setCellValueFactory(data -> data.getValue().phoneProperty());
        addressCol.setCellValueFactory(data -> data.getValue().addressProperty());
        orderIdCol.setCellValueFactory(data -> data.getValue().orderIdProperty().asObject());
        orderDateCol.setCellValueFactory(data -> data.getValue().orderDateProperty());
        empIdCol.setCellValueFactory(data -> data.getValue().empIdProperty().asObject());
    }

    //get data from order_detail database
    private void loadOrders() {
        try {
            Connection conn = DatabaseUtil.getConnection();

            String sql = "SELECT customer_id, order_id, customer_name, phone, address, total_amount, order_date, emp_id " +
                    "FROM order_detail " +
                    "ORDER BY order_date DESC";

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            orderList.clear();
            while (rs.next()) {
                int customerId = rs.getInt("customer_id");
                int orderId = rs.getInt("order_id");
                String name = rs.getString("customer_name");
                String phone = rs.getString("phone");
                String address = rs.getString("address");
                double total = rs.getDouble("total_amount");
                String orderDate = rs.getString("order_date");
                int empId = rs.getInt("emp_id");

                orderList.add(new CustomerOrder(customerId, orderId, name, phone, address, total, orderDate, empId));
            }

            orderTable.setItems(orderList);
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Failed to load orders from order_detail");
        }
    }

    //add order view button
    private void addButtonToTable() {
        actionCol.setPrefWidth(150);
        actionCol.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button("View Order");

            {
                btn.setOnAction(event -> {
                    CustomerOrder order = getTableView().getItems().get(getIndex());
                    // Use the reusable service
                    OrderDetailService.showArchivedOrderDetail(order.getOrderId());
                });
                btn.setStyle("-fx-background-color: #A8D47A; -fx-text-fill: white; -fx-background-radius: 5;-fx-cursor:hand");
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox box = new HBox(btn);
                    box.setAlignment(Pos.CENTER);
                    box.setSpacing(5);
                    setGraphic(box);
                    setAlignment(Pos.CENTER);
                }
            }
        });
    }
}