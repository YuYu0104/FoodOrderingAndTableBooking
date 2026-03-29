package org.example.smoothieshop.Admin.Employee;

public class Employee {
    private int id;
    private String name;
    private String phone;
    private String gender;
    private int age;
    private String role;

    public Employee(int id, String name, String phone, String gender, int age, String role) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.gender = gender;
        this.age = age;
        this.role = role;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getGender() { return gender; }
    public int getAge() { return age; }
    public String getRole() { return role; }
}
