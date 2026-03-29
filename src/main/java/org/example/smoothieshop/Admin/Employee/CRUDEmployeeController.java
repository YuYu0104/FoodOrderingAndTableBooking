package org.example.smoothieshop.Admin.Employee;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.smoothieshop.utils.DatabaseUtil;
import org.example.smoothieshop.utils.AlertUtil;
import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

public class CRUDEmployeeController implements Initializable {

    // Table Components
    @FXML private TableView<Employee> employeeTable;
    @FXML private TableColumn<Employee, Integer> colId;
    @FXML private TableColumn<Employee, String> colName;
    @FXML private TableColumn<Employee, String> colPhone;
    @FXML private TableColumn<Employee, String> colGender;
    @FXML private TableColumn<Employee, Integer> colAge;
    @FXML private TableColumn<Employee, String> colRole;

    // Form Components
    @FXML private TextField txtEmpId;
    @FXML private TextField txtName;
    @FXML private PasswordField txtPassword;
    @FXML private PasswordField txtConfirmPassword;
    @FXML private TextField txtPhone;
    @FXML private ComboBox<String> cmbGender;
    @FXML private TextField txtAge;
    @FXML private ComboBox<String> cmbRole;

    // Buttons
    @FXML private Button btnAdd;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;
    @FXML private Button btnClear;

    // Search Components
    @FXML private TextField txtSearch;
    @FXML private Button btnSearch;

    // Data
    private ObservableList<Employee> employeeList = FXCollections.observableArrayList();
    private FilteredList<Employee> filteredList;
    private Employee selectedEmployee = null;
    private boolean isAddingNew = true;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        setupButtonActions();
        setupTableSelection();
        loadEmployees();
        setupSearch();
        setupPasswordHandling();
    }

    private void setupTableColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colGender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        colAge.setCellValueFactory(new PropertyValueFactory<>("age"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));
    }

    private void setupButtonActions() {
        btnAdd.setOnAction(event -> addEmployee());
        btnUpdate.setOnAction(event -> updateEmployee());
        btnDelete.setOnAction(event -> deleteEmployee());
        btnClear.setOnAction(event -> clearForm());
        btnAdd.setDisable(false);
        btnUpdate.setDisable(true);
    }

    private void setupTableSelection() {
        employeeTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedEmployee = newSelection;
                loadEmployeeToForm(newSelection);
                isAddingNew = false;
                btnAdd.setDisable(true);
                btnUpdate.setDisable(false);
            }
        });
    }

    private void setupPasswordHandling() {
        // Add confirmation password field visibility
        txtConfirmPassword.setVisible(false);

        // When adding new, show confirm password
        txtName.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.isEmpty()) {
                txtConfirmPassword.setVisible(false);
                isAddingNew = true;
                btnAdd.setDisable(false);
                btnUpdate.setDisable(true);
            }
        });
    }

    private void setupSearch() {
        filteredList = new FilteredList<>(employeeList, p -> true);
        employeeTable.setItems(filteredList);

        txtSearch.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredList.setPredicate(employee -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String lowerCaseFilter = newValue.toLowerCase();
                return employee.getName().toLowerCase().contains(lowerCaseFilter);
            });
        });

        btnSearch.setOnAction(event -> {
            String searchText = txtSearch.getText();
            if (!searchText.isEmpty()) {
                filteredList.setPredicate(employee ->
                        employee.getName().toLowerCase().contains(searchText.toLowerCase()));
            } else {
                filteredList.setPredicate(employee -> true);
            }
        });
    }

    private void loadEmployees() {
        employeeList.clear();
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM employee ORDER BY emp_id")) {

            while (rs.next()) {
                employeeList.add(new Employee(
                        rs.getInt("emp_id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("gender"),
                        rs.getInt("age"),
                        rs.getString("role")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Error loading employees: " + e.getMessage());
        }
    }

    private void addEmployee() {
        if (!validateFormForAdd()) return;

        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "INSERT INTO employee (name, password, phone, gender, age, role) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            stmt.setString(1, txtName.getText());
            stmt.setString(2, txtPassword.getText()); // Store hashed password in real app
            stmt.setString(3, txtPhone.getText());
            stmt.setString(4, cmbGender.getValue());
            stmt.setInt(5, Integer.parseInt(txtAge.getText()));
            stmt.setString(6, cmbRole.getValue());

            int rows = stmt.executeUpdate();

            if (rows > 0) {
                // Get generated ID
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    txtEmpId.setText(String.valueOf(rs.getInt(1)));
                }

                AlertUtil.showSuccess("Employee added successfully!");
                loadEmployees();
                clearForm();
            }

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Error adding employee: " + e.getMessage());
        }
    }

    private void updateEmployee() {
        if (selectedEmployee == null) {
            AlertUtil.showWarning("Please select an employee to update!");
            return;
        }

        if (!validateFormForUpdate()) return;

        try (Connection conn = DatabaseUtil.getConnection()) {
            // Check if password is being changed
            boolean changePassword = !txtPassword.getText().isEmpty();

            String sql;
            if (changePassword) {
                sql = "UPDATE employee SET name=?, password=?, phone=?, gender=?, age=?, role=? WHERE emp_id=?";
            } else {
                sql = "UPDATE employee SET name=?, phone=?, gender=?, age=?, role=? WHERE emp_id=?";
            }

            PreparedStatement stmt = conn.prepareStatement(sql);

            int paramIndex = 1;
            stmt.setString(paramIndex++, txtName.getText());

            if (changePassword) {
                stmt.setString(paramIndex++, txtPassword.getText()); // Store hashed password in real app
            }

            stmt.setString(paramIndex++, txtPhone.getText());
            stmt.setString(paramIndex++, cmbGender.getValue());
            stmt.setInt(paramIndex++, Integer.parseInt(txtAge.getText()));
            stmt.setString(paramIndex++, cmbRole.getValue());
            stmt.setInt(paramIndex, selectedEmployee.getId());

            int rows = stmt.executeUpdate();

            if (rows > 0) {
                AlertUtil.showSuccess("Employee updated successfully!");
                loadEmployees();
                clearForm();
                selectedEmployee = null;
            }

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Error updating employee: " + e.getMessage());
        }
    }

    private void deleteEmployee() {
        if (selectedEmployee == null) {
            AlertUtil.showWarning("Please select an employee to delete!");
            return;
        }

        // Prevent deleting yourself if you're logged in
        // String currentUser = LoginController.getCurrentUser(); // Uncomment if you have login system
        // if (selectedEmployee.getName().equals(currentUser)) {
        //     AlertUtil.showWarning("You cannot delete your own account!");
        //     return;
        // }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Employee");
        confirm.setContentText("Are you sure you want to delete: " + selectedEmployee.getName() + "?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try (Connection conn = DatabaseUtil.getConnection()) {
                    String sql = "DELETE FROM employee WHERE emp_id=?";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setInt(1, selectedEmployee.getId());

                    int rows = stmt.executeUpdate();

                    if (rows > 0) {
                        AlertUtil.showSuccess("Employee deleted successfully!");
                        loadEmployees();
                        clearForm();
                        selectedEmployee = null;

                        // Reset IDs after deletion
                        resetEmployeeIds();
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                    AlertUtil.showError("Error deleting employee: " + e.getMessage());
                }
            }
        });
    }

    private void resetEmployeeIds() {
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement()) {

            String[] sqlStatements = {
                    "SET @count = 0",
                    "UPDATE employee SET emp_id = @count:=@count+1 ORDER BY emp_id",
                    "ALTER TABLE employee AUTO_INCREMENT = 1"
            };

            for (String sql : sqlStatements) {
                stmt.execute(sql);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void clearForm() {
        txtEmpId.clear();
        txtName.clear();
        txtPassword.clear();
        txtConfirmPassword.clear();
        txtConfirmPassword.setVisible(false);
        txtPhone.clear();
        cmbGender.getSelectionModel().clearSelection();
        txtAge.clear();
        cmbRole.getSelectionModel().clearSelection();
        txtSearch.clear();
        employeeTable.getSelectionModel().clearSelection();
        selectedEmployee = null;
        isAddingNew = true;
        btnAdd.setDisable(false);
        btnUpdate.setDisable(true);

        // Reset search filter
        if (filteredList != null) {
            filteredList.setPredicate(employee -> true);
        }
    }

    private void loadEmployeeToForm(Employee employee) {
        txtEmpId.setText(String.valueOf(employee.getId()));
        txtName.setText(employee.getName());
        // DO NOT LOAD PASSWORD - for security
        txtPassword.clear();
        txtPassword.setPromptText("Leave empty to keep current password");
        txtConfirmPassword.setVisible(false);
        txtPhone.setText(employee.getPhone());
        cmbGender.setValue(employee.getGender());
        txtAge.setText(String.valueOf(employee.getAge()));
        cmbRole.setValue(employee.getRole());
    }

    private boolean validateFormForAdd() {
        // Basic validation
        if (txtName.getText().isEmpty() ||
                txtPassword.getText().isEmpty() ||
                txtPhone.getText().isEmpty() ||
                cmbGender.getValue() == null ||
                txtAge.getText().isEmpty() ||
                cmbRole.getValue() == null) {
            AlertUtil.showWarning("Please fill all required fields!");
            return false;
        }

        // Password confirmation for new employees
        if (!txtConfirmPassword.isVisible()) {
            txtConfirmPassword.setVisible(true);
            AlertUtil.showInfo("Please confirm the password");
            return false;
        }

        if (!txtPassword.getText().equals(txtConfirmPassword.getText())) {
            AlertUtil.showWarning("Passwords do not match!");
            return false;
        }

        // Age validation
        try {
            int age = Integer.parseInt(txtAge.getText());
            if (age < 18 || age > 65) {
                AlertUtil.showWarning("Age must be between 18 and 65!");
                return false;
            }
        } catch (NumberFormatException e) {
            AlertUtil.showWarning("Age must be a valid number!");
            return false;
        }

        // Phone validation
        String phone = txtPhone.getText();
        if (!phone.matches("\\d{10,15}")) {
            AlertUtil.showWarning("Phone number must be 10-15 digits!");
            return false;
        }

        // Check if employee already exists
        if (employeeExists(txtName.getText())) {
            AlertUtil.showWarning("An employee with this name already exists!");
            return false;
        }

        return true;
    }

    private boolean validateFormForUpdate() {
        // Basic validation (password is optional for updates)
        if (txtName.getText().isEmpty() ||
                txtPhone.getText().isEmpty() ||
                cmbGender.getValue() == null ||
                txtAge.getText().isEmpty() ||
                cmbRole.getValue() == null) {
            AlertUtil.showWarning("Please fill all required fields!");
            return false;
        }

        // If password is provided, validate it
        if (!txtPassword.getText().isEmpty()) {
            txtConfirmPassword.setVisible(true);
            if (!txtPassword.getText().equals(txtConfirmPassword.getText())) {
                AlertUtil.showWarning("Passwords do not match!");
                return false;
            }
        }

        // Age validation
        try {
            int age = Integer.parseInt(txtAge.getText());
            if (age < 18 || age > 65) {
                AlertUtil.showWarning("Age must be between 18 and 65!");
                return false;
            }
        } catch (NumberFormatException e) {
            AlertUtil.showWarning("Age must be a valid number!");
            return false;
        }

        // Phone validation
        String phone = txtPhone.getText();
        if (!phone.matches("\\d{10,15}")) {
            AlertUtil.showWarning("Phone number must be 10-15 digits!");
            return false;
        }

        return true;
    }

    private boolean employeeExists(String name) {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT COUNT(*) FROM employee WHERE name = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}