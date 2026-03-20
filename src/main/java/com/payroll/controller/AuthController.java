package com.payroll.controller;

import com.payroll.database.DatabaseManager;
import com.payroll.model.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuthController {
    private final Connection conn;
    private static User currentUser;

    public AuthController() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    public User login(String username, String password) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM users WHERE username=? AND password=?");
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                currentUser = new User(rs.getInt("user_id"), rs.getString("username"),
                    rs.getString("password"), rs.getString("role"));
                return currentUser;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public static User getCurrentUser() { return currentUser; }
    public static void logout() { currentUser = null; }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        try {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM users");
            while (rs.next()) {
                list.add(new User(rs.getInt("user_id"), rs.getString("username"),
                    rs.getString("password"), rs.getString("role")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean addUser(String username, String password, String role) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users(username,password,role) VALUES(?,?,?)");
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, role);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteUser(int userId) {
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE user_id=?");
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
