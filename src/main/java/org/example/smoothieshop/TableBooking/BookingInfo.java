package org.example.smoothieshop.TableBooking;

public class BookingInfo {

    private String tableName;
    private String tableType;
    private String floor;
    private String customerName;
    private String phone;
    private String startTime;
    private String endTime;
    private String duration;
    private String status;
    private boolean isExpired;

    public BookingInfo(String tableName, String tableType, String floor, String customerName,
                       String phone, String startTime, String endTime, String duration, String status) {

        this.tableName = tableName;
        this.tableType = tableType;
        this.floor = floor;
        this.customerName = customerName;
        this.phone = phone;
        this.startTime = startTime;
        this.endTime = endTime;
        this.duration = duration;
        this.status = status;
        this.isExpired = "Completed".equals(status) || "Expired".equals(status);
    }

    // Getters and Setters
    public String getTableName() { return tableName; }
    public String getTableType() { return tableType; }
    public String getFloor() { return floor; }
    public String getCustomerName() { return customerName; }
    public String getPhone() { return phone; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
    public String getDuration() { return duration; }
    public String getStatus() { return status; }
    public boolean isExpired() { return isExpired; }

    public void setTableName(String tableName) { this.tableName = tableName; }
    public void setTableType(String tableType) { this.tableType = tableType; }
    public void setFloor(String floor) { this.floor = floor; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
    public void setDuration(String duration) { this.duration = duration; }

    public void setStatus(String status) {
        this.status = status;
        this.isExpired = "Completed".equals(status) || "Expired".equals(status);
    }

}