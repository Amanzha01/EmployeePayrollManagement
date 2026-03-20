package com.payroll.model;

public class Employee {
    private int employeeId;
    private String name;
    private String department;
    private String designation;
    private double basicSalary;
    private String email;
    private String phone;
    private String joinDate;

    public Employee() {}

    public Employee(int id, String name, String department, String designation,
                    double basicSalary, String email, String phone, String joinDate) {
        this.employeeId = id;
        this.name = name;
        this.department = department;
        this.designation = designation;
        this.basicSalary = basicSalary;
        this.email = email;
        this.phone = phone;
        this.joinDate = joinDate;
    }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int id) { this.employeeId = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDepartment() { return department; }
    public void setDepartment(String dept) { this.department = dept; }
    public String getDesignation() { return designation; }
    public void setDesignation(String desig) { this.designation = desig; }
    public double getBasicSalary() { return basicSalary; }
    public void setBasicSalary(double sal) { this.basicSalary = sal; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getJoinDate() { return joinDate; }
    public void setJoinDate(String date) { this.joinDate = date; }

    @Override public String toString() { return name + " (" + department + ")"; }
}
