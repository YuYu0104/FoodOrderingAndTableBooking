package org.example.smoothieshop.TableBooking;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/foodording";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "06446100";

    private Connection connection;

    public void init() {
        try {
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("Database connected successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Get all the tables from the database and add them to the list.
    public List<TableItem> loadTables() {
        List<TableItem> tables = new ArrayList<>();
        String sql = "SELECT id, name, type, color, is_booked FROM tables";

        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String type = rs.getString("type");
                String color = rs.getString("color");
                boolean isBooked = rs.getBoolean("is_booked");

                TableItem table = new TableItem(id, name, type, color);//obj
                if (isBooked) {
                    table.setBooked(true);
                }
                tables.add(table);
                System.out.println("Loaded table: " + name + " - " + type + " - " + color + " - Booked: " + isBooked);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tables;
    }

    public boolean isConnectionValid() {
        try {
            return connection != null && !connection.isClosed() && connection.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }

    //Checks if there is an active booking on the table.
    public boolean isTableBooked(int tableId) {
        // Check if table has any ACTIVE bookings (end_time > current time)
        String sql = "SELECT COUNT(*) FROM bookings WHERE table_id = ? AND end_time > NOW()";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, tableId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

     // Checks for overlapping bookings
    //true = overlapping bookings
    //false = no overlapping bookings
    public boolean hasOverlappingBooking(int tableId, LocalDateTime start, LocalDateTime end) {
        String sql = "SELECT COUNT(*) FROM bookings WHERE table_id = ? AND " +
                "((start_time < ? AND end_time > ?) OR " +
                "(start_time >= ? AND start_time < ?) OR " +
                "(end_time > ? AND end_time <= ?))";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, tableId);
            pstmt.setTimestamp(2, Timestamp.valueOf(end));
            pstmt.setTimestamp(3, Timestamp.valueOf(start));
            pstmt.setTimestamp(4, Timestamp.valueOf(start));
            pstmt.setTimestamp(5, Timestamp.valueOf(end));
            pstmt.setTimestamp(6, Timestamp.valueOf(start));
            pstmt.setTimestamp(7, Timestamp.valueOf(end));

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean saveBookingWithCustomer(int tableId, LocalDateTime start, LocalDateTime end,
                                           String customerName, String phoneNumber) {
        // Check for overlapping bookings first
        if (hasOverlappingBooking(tableId, start, end)) {
            return false;
        }

        String sql = "INSERT INTO bookings (table_id, start_time, end_time, customer_name, phone_number) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, tableId);
            pstmt.setTimestamp(2, Timestamp.valueOf(start));
            pstmt.setTimestamp(3, Timestamp.valueOf(end));
            pstmt.setString(4, customerName);
            pstmt.setString(5, phoneNumber);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Remove or update this method since we don't manually set booked status anymore
    public void setTableBooked(int tableId, boolean booked) {
        // We don't need this method anymore since we check booking times dynamically
        System.out.println("setTableBooked is deprecated - using time-based checking instead");
    }

    // Add method to clean up old bookings (optional)
    public void cleanupOldBookings() {
        String sql = "DELETE FROM bookings WHERE end_time < NOW() - INTERVAL 1 DAY";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Add this method to automatically delete expired bookings
    public void deleteExpiredBookings() {
        if (!isConnectionValid()) {
            System.out.println("Database connection not valid, reconnecting...");
            init(); // Reconnect
        }

        String sql = "DELETE FROM bookings WHERE end_time < NOW()";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            int deletedCount = pstmt.executeUpdate();
            if (deletedCount > 0) {
                System.out.println("Auto-deleted " + deletedCount + " expired bookings");
            }
        } catch (SQLException e) {
            System.err.println("Error deleting expired bookings: " + e.getMessage());
            // Don't throw exception for auto-delete operations
        }
    }

    // Add getConnection method
    public Connection getConnection() {
        return connection;
    }

    // Close connection when done
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}