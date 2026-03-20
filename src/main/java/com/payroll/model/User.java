package com.payroll.model;

public class User {
    private int userId;
    private String username;
    private String password;
    private String role;

    public User() {}
    public User(int id, String username, String password, String role) {
        this.userId = id; this.username = username;
        this.password = password; this.role = role;
    }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public boolean isAdmin() { return "ADMIN".equals(role); }
}
