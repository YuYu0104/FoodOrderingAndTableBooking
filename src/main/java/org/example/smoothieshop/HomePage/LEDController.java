package org.example.smoothieshop.HomePage;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import org.example.smoothieshop.utils.DatabaseUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LEDController {

    @FXML
    private TextArea textArea;

    // Method to save/update text in database
    private void saveTextToDatabase(String text) {

        try {
            Connection connection = DatabaseUtil.getConnection();
            // Check if text already exists
            String checkSql = "SELECT COUNT(*) FROM text_data WHERE id = 1";
            try (PreparedStatement checkStmt = connection.prepareStatement(checkSql)) {
                ResultSet rs = checkStmt.executeQuery();
                rs.next();
                int count = rs.getInt(1);

                if (count > 0) {
                    // Update existing text
                    String updateSql = "UPDATE text_data SET text_content = ? WHERE id = 1";
                    try (PreparedStatement updateStmt = connection.prepareStatement(updateSql)) {
                        updateStmt.setString(1, text);
                        updateStmt.executeUpdate();
                        System.out.println("Text updated in database");
                    }
                } else {
                    // Insert new text
                    String insertSql = "INSERT INTO text_data (id, text_content) VALUES (1, ?)";
                    try (PreparedStatement insertStmt = connection.prepareStatement(insertSql)) {
                        insertStmt.setString(1, text);
                        insertStmt.executeUpdate();
                        System.out.println("Text saved to database");
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handleClearText(ActionEvent event) {
        String currentText = textArea.getText();
        saveTextToDatabase(currentText);
        textArea.clear(); // Clear the text area after saving
    }

    // Optional: Save text when user presses Enter or focuses out
    @FXML
    void handleTextChange(ActionEvent event) {
        String currentText = textArea.getText();
        saveTextToDatabase(currentText);
    }
}