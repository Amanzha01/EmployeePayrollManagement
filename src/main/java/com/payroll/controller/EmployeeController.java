package com.payroll.controller;

import com.payroll.database.DatabaseManager;
import com.payroll.model.Employee;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeController {
    private final Connection conn;

    public EmployeeController() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    public List<Employee> getAllEmployees() {
        List<Employee> list = new ArrayList<>();
        try {
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT * FROM employees ORDER BY name");
            while (rs.next()) {
                list.add(mapEmployee(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Employee getEmployeeById(int id) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM employees WHERE employee_id = ?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapEmployee(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean addEmployee(Employee emp) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO employees(name,department,designation,basic_salary,email,phone,join_date) VALUES(?,?,?,?,?,?,?)");
            ps.setString(1, emp.getName());
            ps.setString(2, emp.getDepartment());
            ps.setString(3, emp.getDesignation());
            ps.setDouble(4, emp.getBasicSalary());
            ps.setString(5, emp.getEmail());
            ps.setString(6, emp.getPhone());
            ps.setString(7, emp.getJoinDate());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateEmployee(Employee emp) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE employees SET name=?,department=?,designation=?,basic_salary=?,email=?,phone=?,join_date=? WHERE employee_id=?");
            ps.setString(1, emp.getName());
            ps.setString(2, emp.getDepartment());
            ps.setString(3, emp.getDesignation());
            ps.setDouble(4, emp.getBasicSalary());
            ps.setString(5, emp.getEmail());
            ps.setString(6, emp.getPhone());
            ps.setString(7, emp.getJoinDate());
            ps.setInt(8, emp.getEmployeeId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteEmployee(int id) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM employees WHERE employee_id=?");
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<String> getDepartments() {
        List<String> depts = new ArrayList<>();
        try {
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT DISTINCT department FROM employees ORDER BY department");
            while (rs.next()) depts.add(rs.getString("department"));
        } catch (SQLException e) { e.printStackTrace(); }
        return depts;
    }

    private Employee mapEmployee(ResultSet rs) throws SQLException {
        return new Employee(
            rs.getInt("employee_id"), rs.getString("name"),
            rs.getString("department"), rs.getString("designation"),
            rs.getDouble("basic_salary"), rs.getString("email"),
            rs.getString("phone"), rs.getString("join_date")
        );
    }
}
