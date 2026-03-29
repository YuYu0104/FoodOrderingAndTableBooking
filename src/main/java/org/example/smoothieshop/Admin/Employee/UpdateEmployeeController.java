package org.example.smoothieshop.Admin.Employee;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import org.example.smoothieshop.utils.AlertUtil;
import org.example.smoothieshop.utils.DatabaseUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UpdateEmployeeController {

    @FXML
    private TextField AdminAge;
    @FXML
    private TextField AdminGender;
    @FXML
    private ComboBox<String> AdminNameComboBox;
    @FXML
    private TextField AdminPassword;
    @FXML
    private TextField AdminPhone;
    @FXML
    private TextField AdminRole;

    @FXML
    public void initialize() {
        loadEmployeeNames();
        AdminNameComboBox.setOnAction(event -> loadEmployeeData());
    }

    //take name from database
    private void loadEmployeeNames() {
        ObservableList<String> names = FXCollections.observableArrayList();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            String query = "SELECT name FROM employee";
            stmt = conn.prepareStatement(query);
            rs = stmt.executeQuery();

            while (rs.next()) {
                names.add(rs.getString("name"));
            }

            AdminNameComboBox.setItems(names);
        } catch (SQLException e) {
            AlertUtil.showError(e.getMessage());
            e.printStackTrace();
        }
    }

    //if employee type name auto fill other filed information
    private void loadEmployeeData() {
        String selectedName = AdminNameComboBox.getValue();
        if (selectedName == null) return;

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            String query = "SELECT * FROM employee WHERE name = ?";
            stmt = conn.prepareStatement(query);
            stmt.setString(1, selectedName);
            rs = stmt.executeQuery();

            if (rs.next()) {
                AdminPassword.setText(rs.getString("password"));
                AdminPhone.setText(rs.getString("phone"));
                AdminGender.setText(rs.getString("gender"));
                AdminAge.setText(String.valueOf(rs.getInt("age")));
                AdminRole.setText(rs.getString("role"));
            }
        } catch (SQLException e) {
            AlertUtil.showError(e.getMessage());
            e.printStackTrace();
        }
    }

    //Update to the database
    @FXML
    void AddEmployeeToDatabase(ActionEvent event) {
        String selectedName = AdminNameComboBox.getValue();
        if (selectedName == null) {
            AlertUtil.showWarning("Please select an employee first!");
            return;
        }

        String password = AdminPassword.getText();
        String phone = AdminPhone.getText();
        String gender = AdminGender.getText();
        String ageText = AdminAge.getText();
        String role = AdminRole.getText();

        // Validation
        if (password.isEmpty() || phone.isEmpty() || gender.isEmpty() || ageText.isEmpty() || role.isEmpty()) {
            AlertUtil.showWarning("Please fill all fields!");
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException e) {
            AlertUtil.showError("Age must be a number!");
            return;
        }

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "UPDATE employee SET password=?, phone=?, gender=?, age=?, role=? WHERE name=?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, password);
            stmt.setString(2, phone);
            stmt.setString(3, gender);
            stmt.setInt(4, age);
            stmt.setString(5, role);
            stmt.setString(6, selectedName);

            int rows = stmt.executeUpdate();

            if (rows > 0) {

                clearFields();
            } else {
                AlertUtil.showWarning("No employee found with that name!");
            }
        } catch (SQLException e) {
            AlertUtil.showError(e.getMessage());
            e.printStackTrace();
        }
    }

    private void clearFields() {
        AdminNameComboBox.getSelectionModel().clearSelection();
        AdminPassword.clear();
        AdminPhone.clear();
        AdminGender.clear();
        AdminAge.clear();
        AdminRole.clear();
    }
}