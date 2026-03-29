package org.example.smoothieshop.Customer;

import javafx.beans.property.*;

public class CustomerOrder {
    private final IntegerProperty customerId;
    private final IntegerProperty orderId;
    private final StringProperty name;
    private final StringProperty phone;
    private final StringProperty address;
    private final DoubleProperty total;
    private final StringProperty orderDate;
    private final BooleanProperty selected;
    private final IntegerProperty empId;
    private final StringProperty paymentScreenshot;  // New property

    public CustomerOrder(int customerId, int orderId, String name, String phone,
                         String address, double total, String orderDate, int empId) {
        this.customerId = new SimpleIntegerProperty(customerId);
        this.orderId = new SimpleIntegerProperty(orderId);
        this.name = new SimpleStringProperty(name);
        this.phone = new SimpleStringProperty(phone);
        this.address = new SimpleStringProperty(address);
        this.total = new SimpleDoubleProperty(total);
        this.orderDate = new SimpleStringProperty(orderDate);
        this.empId = new SimpleIntegerProperty(empId);
        this.selected = new SimpleBooleanProperty(false);
        this.paymentScreenshot = new SimpleStringProperty("");  // Initialize as empty
    }

    // New constructor with payment screenshot parameter
    public CustomerOrder(int customerId, int orderId, String name, String phone,
                         String address, double total, String orderDate,
                         int empId, String paymentScreenshot) {
        this.customerId = new SimpleIntegerProperty(customerId);
        this.orderId = new SimpleIntegerProperty(orderId);
        this.name = new SimpleStringProperty(name);
        this.phone = new SimpleStringProperty(phone);
        this.address = new SimpleStringProperty(address);
        this.total = new SimpleDoubleProperty(total);
        this.orderDate = new SimpleStringProperty(orderDate);
        this.empId = new SimpleIntegerProperty(empId);
        this.selected = new SimpleBooleanProperty(false);
        this.paymentScreenshot = new SimpleStringProperty(paymentScreenshot != null ? paymentScreenshot : "");
    }

    // Getter for payment screenshot
    public String getPaymentScreenshot() {
        return paymentScreenshot.get();
    }

    // Setter for payment screenshot
    public void setPaymentScreenshot(String paymentScreenshot) {
        this.paymentScreenshot.set(paymentScreenshot != null ? paymentScreenshot : "");
    }

    // Property method for payment screenshot
    public StringProperty paymentScreenshotProperty() {
        return paymentScreenshot;
    }

    // Getter for empId
    public int getEmpId() {
        return empId.get();
    }

    // Property method for empId
    public IntegerProperty empIdProperty() {
        return empId;
    }

    public int getCustomerId() {
        return customerId.get();
    }

    public IntegerProperty customerIdProperty() {
        return customerId;
    }

    public int getOrderId() {
        return orderId.get();
    }

    public IntegerProperty orderIdProperty() {
        return orderId;
    }

    public String getName() {
        return name.get();
    }

    public void setName(String name) {
        this.name.set(name);
    }

    public StringProperty nameProperty() {
        return name;
    }

    public String getPhone() {
        return phone.get();
    }

    public void setPhone(String phone) {
        this.phone.set(phone);
    }

    public StringProperty phoneProperty() {
        return phone;
    }

    public String getAddress() {
        return address.get();
    }

    public void setAddress(String address) {
        this.address.set(address);
    }

    public StringProperty addressProperty() {
        return address;
    }

    public double getTotal() {
        return total.get();
    }

    public void setTotal(double total) {
        this.total.set(total);
    }

    public DoubleProperty totalProperty() {
        return total;
    }

    public String getOrderDate() {
        return orderDate.get();
    }

    public void setOrderDate(String orderDate) {
        this.orderDate.set(orderDate);
    }

    public StringProperty orderDateProperty() {
        return orderDate;
    }


    public boolean isSelected() {
        return selected.get();
    }

    public void setSelected(boolean selected) {
        this.selected.set(selected);
    }

    public BooleanProperty selectedProperty() {
        return selected;
    }


    @Override
    public String toString() {
        return "CustomerOrder{" +
                "orderId=" + orderId.get() +
                ", name='" + name.get() + '\'' +
                ", phone='" + phone.get() + '\'' +
                ", orderDate='" + orderDate.get() + '\'' +
                ", paymentScreenshot='" + paymentScreenshot.get() + '\'' +
                '}';
    }
}