package org.example.smoothieshop.Menu;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Receipt {
    private int orderId;
    private String customerName;
    private String customerPhone;
    private LocalDateTime orderDate;
    private List<CartItem> items;
    private double subtotal;
    private double discount;
    private double tax;
    private double totalAmount;
    private String paymentMethod;

    public Receipt(int orderId, String customerName, String customerPhone,
                   List<CartItem> items, double subtotal, double discount,
                   double tax, double totalAmount, String paymentMethod) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.orderDate = LocalDateTime.now();
        this.items = items;
        this.subtotal = subtotal;
        this.discount = discount;
        this.tax = tax;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
    }

    public String generateReceipt() {
        StringBuilder receipt = new StringBuilder();

        // Header
        receipt.append("================================\n");
        receipt.append("       MANDALAY MIX & BAKE      \n");
        receipt.append("================================\n");
        receipt.append("Order ID: #").append(String.format("%06d", orderId)).append("\n");
        receipt.append("Date: ").append(orderDate.format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        receipt.append("Customer: ").append(customerName).append("\n");
        receipt.append("Phone: ").append(customerPhone).append("\n");
        receipt.append("Payment: ").append(paymentMethod).append("\n");
        receipt.append("--------------------------------\n");

        // Items
        receipt.append(String.format("%-20s %5s %8s %8s\n",
                "Item", "Qty", "Price", "Total"));
        receipt.append("--------------------------------\n");

        for (CartItem item : items) {
            receipt.append(String.format("%-20s %5d %8.2f %8.2f\n",
                    truncate(item.getName(), 20),
                    item.getQuantity(),
                    item.getPrice(),
                    item.getPrice() * item.getQuantity()));
        }

        // Totals
        receipt.append("================================\n");
        receipt.append(String.format("%-20s %21.2f\n", "Subtotal:", subtotal));

        if (discount > 0) {
            receipt.append(String.format("%-20s %21.2f\n", "Discount:", -discount));
        }

        receipt.append(String.format("%-20s %21.2f\n", "Tax (5%):", tax));
        receipt.append(String.format("%-20s %21.2f\n", "Total:", totalAmount));
        receipt.append("================================\n");
        receipt.append("Payment Method: ").append(paymentMethod).append("\n");
        receipt.append("Thank you for your order!\n");
        receipt.append("================================\n");

        return receipt.toString();
    }

    private String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 3) + "...";
    }

    // Getters
    public int getOrderId() { return orderId; }
    public String getCustomerName() { return customerName; }
    public double getTotalAmount() { return totalAmount; }
    public String getPaymentMethod() { return paymentMethod; }
}