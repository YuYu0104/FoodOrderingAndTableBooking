package org.example.smoothieshop.Admin.Employee;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import org.example.smoothieshop.utils.DatabaseUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class DeleteEmployeeController {

    @FXML
    private TableView<Employee> employeeTable;//this table will display Employee objects in its rows.
    @FXML
    private TableColumn<Employee, Integer> colId;
    @FXML
    private TableColumn<Employee, String> colName;
    @FXML
    private TableColumn<Employee, String> colPhone;
    @FXML
    private TableColumn<Employee, String> colGender;
    @FXML
    private TableColumn<Employee, Integer> colAge;
    @FXML
    private TableColumn<Employee, String> colRole;
    @FXML
    private TableColumn<Employee, Void> colAction; // new column for delete button

    //ObservableList is a JavaFX-specific list.
    //Changes to the list (add, remove, update) automatically notify the UI.
    private ObservableList<Employee> employeeList = FXCollections.observableArrayList();//This is your data model class(employee)

    @FXML
    public void initialize() {
        // Bind columns to Employee fields
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));//// calls getId() in Employee(and get id)
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colGender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        colAge.setCellValueFactory(new PropertyValueFactory<>("age"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));

        addDeleteButtonToTable();
        loadEmployeesFromDatabase();
    }

    //get data from database
    private void loadEmployeesFromDatabase() {
        employeeList.clear();
        try {
          Connection  conn = DatabaseUtil.getConnection();

            String sql = "SELECT * FROM employee ORDER BY emp_id";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {//this value go to employee class
                employeeList.add(new Employee(
                        rs.getInt("emp_id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("gender"),
                        rs.getInt("age"),
                        rs.getString("role")
                ));
            }

            employeeTable.setItems(employeeList);
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //create delete button and get index of want delete
    private void addDeleteButtonToTable() {

        //collAction is (action column)
        colAction.setCellFactory(param -> new TableCell<>() {//creates a new anonymous TableCell object for this column.
            private final Button deleteBtn = new Button("Delete");

            {
                deleteBtn.setStyle("-fx-background-color:   #A8D47A; -fx-text-fill: white; -fx-background-radius: 5;-fx-cursor:hand");
                deleteBtn.setOnAction(event -> {

                    Employee employee = getTableView().getItems().get(getIndex());//Retrieve Employee information in the currently selected row.
                    deleteEmployee(employee);
                });
            }

            @Override
            //This code defines how to add a Delete Button to a table cell.
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);//call super calsss(super=TableCell)
                //cell has not data remove button
                if (empty) {
                    setGraphic(null);// // delete Button
                } else {
                    HBox box = new HBox(deleteBtn);//cell has data
                    box.setStyle("-fx-alignment: CENTER;");
                    setGraphic(box);
                }
            }
        });
    }

    //delete employee from database
    private void deleteEmployee(Employee employee) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText(null);
        confirm.setContentText("Are you sure you want to delete employee: " + employee.getName() + "?");
        //checks if the user clicked a button.

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    Connection conn = DatabaseUtil.getConnection();
                    // Delete selected employee
                    String sql = "DELETE FROM employee WHERE emp_id = ?";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setInt(1, employee.getId());
                    stmt.executeUpdate();

                    conn.close();

                    // 🔹 reset id
                    resetEmployeeIds();

                    // 🔹 get data from database
                    loadEmployeesFromDatabase();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    // reset id
    private void resetEmployeeIds() {
        try {
            Connection conn =DatabaseUtil.getConnection();

            // Do after delete//restart and re count of Id number
            String[] sqlStatements = {
                    "SET @count = 0",
                    "UPDATE employee SET emp_id = @count:=@count+1 ORDER BY emp_id",//I will set the id to 1 2 3.
                    "ALTER TABLE employee AUTO_INCREMENT = 1"//If  add new data, the ID will start from 1.
            };

            Statement stmt = conn.createStatement();
            for (String sql : sqlStatements) {//for all row in table
                stmt.execute(sql);
            }

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
