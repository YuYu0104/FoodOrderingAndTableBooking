package org.example.smoothieshop.TableBooking;

public class TableItem {
    private int id;
    private String name;
    private String type;
    private String color;
    private boolean isBooked;

    public TableItem(int id, String name, String type, String color) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.color = color;
        this.isBooked = false;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public boolean isBooked() { return isBooked; }
    public void setBooked(boolean booked) { isBooked = booked; }

    @Override
    public String toString() {
        return "TableItem{id=" + id + ", name='" + name + "', type='" + type +
                "', color='" + color + "', booked=" + isBooked + "}";
    }
}