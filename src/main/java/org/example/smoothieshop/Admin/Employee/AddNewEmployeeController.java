package org.example.smoothieshop.Admin.Employee;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import org.example.smoothieshop.utils.DatabaseUtil;
import org.example.smoothieshop.utils.AlertUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class AddNewEmployeeController {

    @FXML
    private TextField AdminAge;

    @FXML
    private TextField AdminGender;

    @FXML
    private TextField AdminName;

    @FXML
    private TextField AdminPassword;

    @FXML
    private TextField AdminPhone;

    @FXML
    private TextField AdminRole;

    @FXML
    void AddEmployeeToDatabase(ActionEvent event) {
        String name = AdminName.getText();
        String password = AdminPassword.getText();
        String phone = AdminPhone.getText();
        String gender = AdminGender.getText();
        String age = AdminAge.getText();
        String role = AdminRole.getText();

        if (name.isEmpty() || password.isEmpty() || phone.isEmpty() || gender.isEmpty() || age.isEmpty() || role.isEmpty()) {
            AlertUtil.showWarning("Please fill all fields");
            return;
        }

        try {

           Connection conn = DatabaseUtil.getConnection();

            String sql = "INSERT INTO employee (name, password, phone, gender, age, role) VALUES (?, ?, ?, ?, ?, ?)";//SQL statement//The ? marks are placeholders — you will fill them later with Java variables.
            PreparedStatement stmt = conn.prepareStatement(sql);//PreparedStatement helps prevent SQL injection (a security problem).
            stmt.setString(1, name);//These lines replace each ? in the SQL command with your actual data.  ...setString(1, name) → replaces first ? with the variable name.
            stmt.setString(2, password);
            stmt.setString(3, phone);
            stmt.setString(4, gender);
            stmt.setInt(5, Integer.parseInt(age));
            stmt.setString(6, role);

            int rows = stmt.executeUpdate();//This actually sends the SQL command to MySQL.//executeUpdate() runs the query and returns the number of rows affected (inserted, updated, or deleted).

            //it means the insert was successful.
            if (rows > 0) {
                clearFields();
            }

        } catch (Exception e) {
            e.printStackTrace();//print the full error message and the exact line number
            AlertUtil.showWarning("Database Error");
        }
    }

    private void clearFields() {
        AdminName.clear();
        AdminPassword.clear();
        AdminPhone.clear();
        AdminGender.clear();
        AdminAge.clear();
        AdminRole.clear();
    }



}


