package org.example.smoothieshop.TableBooking;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class BookedInformationController implements Initializable {

    @FXML private TableView<BookingInfo> bookingsTable;
    @FXML private TableColumn<BookingInfo, String> tableColumn;
    @FXML private TableColumn<BookingInfo, String> typeColumn;
    @FXML private TableColumn<BookingInfo, String> floorColumn;
    @FXML private TableColumn<BookingInfo, String> customerNameColumn;
    @FXML private TableColumn<BookingInfo, String> phoneColumn;
    @FXML private TableColumn<BookingInfo, String> startTimeColumn;
    @FXML private TableColumn<BookingInfo, String> endTimeColumn;
    @FXML private TableColumn<BookingInfo, String> durationColumn;
    @FXML private TableColumn<BookingInfo, String> statusColumn;

    @FXML private Label statusLabel;
    @FXML private Label totalBookingsLabel;
    @FXML private Label todayBookingsLabel;
    @FXML private Label upcomingBookingsLabel;

    private DatabaseHelper db;
    private ObservableList<BookingInfo> bookingsData = FXCollections.observableArrayList();
    private Timeline autoRefreshTimeline;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        db = new DatabaseHelper();
        db.init();

        setupTableColumns();//set data to table
        autoDeleteExpiredBookings(); // Delete expired immediately
        loadBookings();//take data from database
        updateStatistics();//count total booking
        setupAutoRefresh();// Auto-refresh and auto-delete every 30 seconds (increased from 10)
    }

    //refresh for delete and count booking
    private void setupAutoRefresh() {

        autoRefreshTimeline = new Timeline(new KeyFrame(Duration.seconds(30), e -> {
            if (isDatabaseConnected()) {
                autoDeleteExpiredBookings(); // Delete expired first
                loadBookings(); // Then reload
            } else {
                // Reconnect if database connection is lost
                db.init();
                if (isDatabaseConnected()) {
                    autoDeleteExpiredBookings();
                    loadBookings();
                }
            }
        }));
        autoRefreshTimeline.setCycleCount(Timeline.INDEFINITE);
        autoRefreshTimeline.play();
    }

    //connect database
    private boolean isDatabaseConnected() {
        try {
            return db.getConnection() != null && !db.getConnection().isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    //auto delete
    private void autoDeleteExpiredBookings() {
        try {
            db.deleteExpiredBookings();
        } catch (Exception e) {
            System.err.println("Error auto-deleting expired bookings: " + e.getMessage());
            // Don't show error to user for auto-delete
        }
    }

    //Inserting data into a table
    private void setupTableColumns() {
        tableColumn.setCellValueFactory(new PropertyValueFactory<>("tableName"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("tableType"));
        floorColumn.setCellValueFactory(new PropertyValueFactory<>("floor"));
        customerNameColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        startTimeColumn.setCellValueFactory(new PropertyValueFactory<>("startTime"));
        endTimeColumn.setCellValueFactory(new PropertyValueFactory<>("endTime"));
        durationColumn.setCellValueFactory(new PropertyValueFactory<>("duration"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Style the status column with real-time updates
        statusColumn.setCellFactory(column -> new TableCell<BookingInfo, String>() {
            @Override
            //Checks whether the status cell contains data before working with the status.
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    updateStatusColor(item);
                }
            }

            //
            //Is the status updated or upcoming?
            private void updateStatusColor(String status) {
                switch (status.toLowerCase()) {
                    case "active":
                        setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold; -fx-background-color: #d5f4e6;");
                        break;
                    case "upcoming":
                        setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold; -fx-background-color: #fdebd0;");
                        break;
                    case "completed":
                        setStyle("-fx-text-fill: #7f8c8d; -fx-font-weight: bold; -fx-background-color: #f8f9f9;");
                        break;
                    case "expired":
                        setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold; -fx-background-color: #fadbd8;");
                        break;
                    default:
                        setStyle("");
                }
            }
        });
    }

    @FXML
    //Pulling bookings from the database
    private void loadBookings() {
        try {
            bookingsData.clear();

            // Only show bookings that haven't ended yet (or ended very recently)
            String sql = "SELECT b.*, t.name as table_name, t.type as table_type, t.color " +
                    "FROM bookings b " +
                    "JOIN tables t ON b.table_id = t.id " +
                    "WHERE b.end_time > NOW() - INTERVAL 5 MINUTE " + // Show bookings that ended in last 5 minutes
                    "ORDER BY b.start_time ASC";

            try (Connection conn = db.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {

                int expiredCount = 0;

                while (rs.next()) {
                    String tableName = rs.getString("table_name");
                    String tableType = rs.getString("table_type");
                    String color = rs.getString("color");
                    String customerName = rs.getString("customer_name");
                    String phone = rs.getString("phone_number");
                    Timestamp startTimestamp = rs.getTimestamp("start_time");
                    Timestamp endTimestamp = rs.getTimestamp("end_time");

                    LocalDateTime startTime = startTimestamp.toLocalDateTime();
                    LocalDateTime endTime = endTimestamp.toLocalDateTime();
                    LocalDateTime now = LocalDateTime.now();

                    // Determine floor based on color
                    String floor = getFloorFromColor(color);

                    // Calculate duration
                    long durationHours = java.time.Duration.between(startTime, endTime).toHours();
                    long durationMinutes = java.time.Duration.between(startTime, endTime).toMinutes() % 60;
                    String duration = durationHours + "h " + durationMinutes + "m";

                    // Determine status with real-time checking
                    String status;
                    if (now.isBefore(startTime)) {
                        status = "Upcoming";
                    } else if (now.isAfter(endTime)) {
                        status = "Completed";
                        expiredCount++;
                    } else {
                        status = "Active";
                    }

                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' hh:mm a");

                    BookingInfo booking = new BookingInfo(
                            tableName,
                            tableType,
                            floor,
                            customerName,
                            phone,
                            startTime.format(formatter),
                            endTime.format(formatter),
                            duration,
                            status
                    );

                    bookingsData.add(booking);
                }

                bookingsTable.setItems(bookingsData);
                updateStatistics();

                if (expiredCount > 0) {
                    statusLabel.setText("Loaded " + bookingsData.size() + " bookings (" + expiredCount + " completed)");
                } else {
                    statusLabel.setText("Loaded " + bookingsData.size() + " active bookings");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading bookings: " + e.getMessage());
            statusLabel.setText("Error loading bookings - Reconnecting...");
            // Try to reconnect
            db.init();
        }
    }

    private String getFloorFromColor(String color) {
        switch (color) {
            case "#3498db": return "Second Floor";
            case "#9b59b6": return "First Floor";
            case "#2ecc71": return "Outdoor";
            default: return "VIP";
        }
    }

    @FXML
    //delete expird bookings
    private void deleteExpiredBookings() {
        try {
            int beforeCount = bookingsData.size();
            db.deleteExpiredBookings();
            loadBookings(); // Refresh the table
            int afterCount = bookingsData.size();
            int deletedCount = beforeCount - afterCount;

            statusLabel.setText("Deleted " + deletedCount + " expired bookings");
        } catch (Exception e) {
            statusLabel.setText("Error deleting expired bookings");
        }
    }

    //count today total booking and upcoming total booking and
    private void updateStatistics() {
        int total = bookingsData.size();

        totalBookingsLabel.setText(String.valueOf(total));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime todayStart = now.toLocalDate().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);

        // Count today's bookings
        long todayCount = bookingsData.stream()
                .filter(booking -> {
                    try {
                        LocalDateTime start = LocalDateTime.parse(booking.getStartTime(),
                                DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' hh:mm a"));
                        return !start.isBefore(todayStart) && start.isBefore(todayEnd);
                    } catch (Exception e) {
                        return false;
                    }
                })
                .count();
        todayBookingsLabel.setText(String.valueOf(todayCount));

        // Count upcoming bookings (next 24 hours)
        LocalDateTime tomorrow = now.plusHours(24);
        long upcomingCount = bookingsData.stream()
                .filter(booking -> {
                    try {
                        LocalDateTime start = LocalDateTime.parse(booking.getStartTime(),
                                DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' hh:mm a"));
                        return start.isBefore(tomorrow) && start.isAfter(now);
                    } catch (Exception e) {
                        return false;
                    }
                })
                .count();
        upcomingBookingsLabel.setText(String.valueOf(upcomingCount));
    }

    @FXML
    private void refreshBookings() {
        try {
            autoDeleteExpiredBookings(); // Delete expired first
            loadBookings(); // Then reload
            statusLabel.setText("Refreshed - Auto-deleted expired bookings");
        } catch (Exception e) {
            statusLabel.setText("Error refreshing - Reconnecting...");
            db.init();
        }
    }

    @FXML
    private void goBack() throws IOException {
        // Stop the auto-refresh timeline FIRST
        if (autoRefreshTimeline != null) {
            autoRefreshTimeline.stop();
        }

        // Then close the database connection
        if (db != null) {
            db.close();
        }

        Parent root = FXMLLoader.load(getClass().getResource("TableBooking/TableBooking.fxml"));
        Stage stage = (Stage) bookingsTable.getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }
}