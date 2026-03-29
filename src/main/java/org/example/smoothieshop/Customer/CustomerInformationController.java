package org.example.smoothieshop.Customer;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import org.example.smoothieshop.utils.AlertUtil;
import org.example.smoothieshop.utils.DatabaseUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class CustomerInformationController {

    @FXML
    private TextField customerNameField;

    @FXML
    private TextField customerPhoneField;

    @FXML
    private TextField customerAddressField;

    // When user clicks "Submit Order" button
    @FXML
    void handleSubmitOrder(ActionEvent event) {
        String name = customerNameField.getText();
        String phone = customerPhoneField.getText();
        String address = customerAddressField.getText();

        if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            AlertUtil.showWarning("Please fill all customer details.");
            return;
        }

        try {
            Connection conn = DatabaseUtil.getConnection();

            // SQL insert query
            String sql = "INSERT INTO customer (name, phone, address) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setString(2, phone);
            stmt.setString(3, address);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                AlertUtil.showInfo("Order and customer info saved successfully!");
                customerNameField.clear();
                customerPhoneField.clear();
                customerAddressField.clear();
            }

            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Could not save data");
        }
    }


}
