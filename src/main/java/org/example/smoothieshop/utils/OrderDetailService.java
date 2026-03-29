package org.example.smoothieshop.utils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class OrderDetailService {


    public static void showOrderDetail(int orderId) {
        try (Connection conn = DatabaseUtil.getConnection()) {
            StringBuilder sb = buildOrderDetails(conn, orderId);
            AlertUtil.showInfo("Order Details - ID: " + orderId + "\n\n" + sb.toString());
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Failed to load order details: " + e.getMessage());
        }
    }


    public static void showArchivedOrderDetail(int orderId) {
        try (Connection conn = DatabaseUtil.getConnection()) {
            StringBuilder sb = buildArchivedOrderDetails(conn, orderId);
            AlertUtil.showInfo("Archived Order Details - ID: " + orderId + "\n\n" + sb.toString());
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Failed to load archived order details: " + e.getMessage());
        }
    }


    private static StringBuilder buildOrderDetails(Connection conn, int orderId) throws Exception {
        String sql = "SELECT item_name, quantity, price FROM order_items WHERE order_id=?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            try (ResultSet rs = stmt.executeQuery()) {
                return buildOrderDetailsString(orderId, rs);
            }
        }
    }


    private static StringBuilder buildArchivedOrderDetails(Connection conn, int orderId) throws Exception {
        String sql = "SELECT item_name, quantity, price FROM order_detail_items WHERE order_id=?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            try (ResultSet rs = stmt.executeQuery()) {
                return buildOrderDetailsString(orderId, rs);
            }
        }
    }


    private static StringBuilder buildOrderDetailsString(int orderId, ResultSet rs) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("════════════════════════════════════════\n");
        sb.append("               ORDER DETAILS\n");
        sb.append("════════════════════════════════════════\n\n");
        sb.append("Order ID: ").append(orderId).append("\n\n");
        sb.append("ORDER ITEMS:\n");
        sb.append("-------------------------------------------\n");

        double total = 0;
        boolean hasItems = false;
        int itemNumber = 1;

        while (rs.next()) {
            String itemName = rs.getString("item_name");
            int quantity = rs.getInt("quantity");
            double price = rs.getDouble("price");
            double itemTotal = quantity * price;
            total += itemTotal;
            hasItems = true;

            sb.append(String.format("%d. %s\n", itemNumber, itemName));
            sb.append(String.format("   %d × %,.0f = %,.0f\n", quantity, price, itemTotal));
            sb.append("-------------------------------------------\n");
            itemNumber++;
        }

        if (hasItems) {
            sb.append(String.format("GRAND TOTAL: %,.0f\n", total));
        } else {
            sb.append("No items found for this order\n");
        }

        sb.append("═══════════════════════════════════════════════\n");

        return sb;
    }
}
