package org.example.smoothieshop.Dashboard;

public class DashboardData {
    private int totalOrders;
    private double totalRevenue;
    private int availableMenuItems;
    private int lowStockItems;
    private int pendingOrders;
    private int completedOrders;
    private double todayRevenue;
    private int todayOrders;

    public DashboardData() {
        // Default constructor
    }

    // Getters and Setters
    public int getTotalOrders() { return totalOrders; }
    public void setTotalOrders(int totalOrders) {
        this.totalOrders = totalOrders;
    }

    public double getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(double totalRevenue) { this.totalRevenue = totalRevenue; }

    public int getAvailableMenuItems() { return availableMenuItems; }
    public void setAvailableMenuItems(int availableMenuItems) { this.availableMenuItems = availableMenuItems; }

    public int getLowStockItems() { return lowStockItems; }
    public void setLowStockItems(int lowStockItems) { this.lowStockItems = lowStockItems; }

    public int getPendingOrders() { return pendingOrders; }
    public void setPendingOrders(int pendingOrders) { this.pendingOrders = pendingOrders; }

    public int getCompletedOrders() { return completedOrders; }
    public void setCompletedOrders(int completedOrders) { this.completedOrders = completedOrders; }

    public double getTodayRevenue() { return todayRevenue; }
    public void setTodayRevenue(double todayRevenue) { this.todayRevenue = todayRevenue; }

    public int getTodayOrders() { return todayOrders; }
    public void setTodayOrders(int todayOrders) { this.todayOrders = todayOrders; }
}
