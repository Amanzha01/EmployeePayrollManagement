package com.payroll.database;

import java.sql.*;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:payroll.db";
    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            createTables();
            insertDefaultData();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static DatabaseManager getInstance() {
        if (instance == null) instance = new DatabaseManager();
        return instance;
    }

    public Connection getConnection() { return connection; }

    private void createTables() throws SQLException {
        Statement stmt = connection.createStatement();

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS users (
                user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL UNIQUE,
                password TEXT NOT NULL,
                role TEXT NOT NULL CHECK(role IN ('ADMIN','HR'))
            )""");

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS employees (
                employee_id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                department TEXT NOT NULL,
                designation TEXT NOT NULL,
                basic_salary REAL NOT NULL,
                email TEXT,
                phone TEXT,
                join_date TEXT
            )""");

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS attendance (
                attendance_id INTEGER PRIMARY KEY AUTOINCREMENT,
                employee_id INTEGER NOT NULL,
                attendance_month TEXT NOT NULL,
                working_days INTEGER NOT NULL,
                overtime_hours REAL DEFAULT 0,
                leave_days INTEGER DEFAULT 0,
                FOREIGN KEY (employee_id) REFERENCES employees(employee_id)
            )""");

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS payroll (
                payroll_id INTEGER PRIMARY KEY AUTOINCREMENT,
                employee_id INTEGER NOT NULL,
                payroll_month TEXT NOT NULL,
                gross_salary REAL NOT NULL,
                deductions REAL NOT NULL,
                net_salary REAL NOT NULL,
                allowances REAL DEFAULT 0,
                overtime_pay REAL DEFAULT 0,
                tax REAL DEFAULT 0,
                pf REAL DEFAULT 0,
                insurance REAL DEFAULT 0,
                FOREIGN KEY (employee_id) REFERENCES employees(employee_id)
            )""");

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS payslip (
                payslip_id INTEGER PRIMARY KEY AUTOINCREMENT,
                payroll_id INTEGER NOT NULL UNIQUE,
                issue_date TEXT NOT NULL,
                FOREIGN KEY (payroll_id) REFERENCES payroll(payroll_id)
            )""");

        stmt.close();
    }

    private void insertDefaultData() throws SQLException {
        PreparedStatement check = connection.prepareStatement(
            "SELECT COUNT(*) FROM users");
        ResultSet rs = check.executeQuery();
        if (rs.getInt(1) == 0) {
            Statement stmt = connection.createStatement();
            stmt.execute("INSERT INTO users(username,password,role) VALUES('admin','admin123','ADMIN')");
            stmt.execute("INSERT INTO users(username,password,role) VALUES('hr','hr123','HR')");
            stmt.execute("INSERT INTO employees(name,department,designation,basic_salary,email,phone,join_date) VALUES('Alice Johnson','Engineering','Senior Engineer',85000,'alice@company.com','9800000001','2022-01-15')");
            stmt.execute("INSERT INTO employees(name,department,designation,basic_salary,email,phone,join_date) VALUES('Bob Smith','Marketing','Marketing Manager',70000,'bob@company.com','9800000002','2021-06-10')");
            stmt.execute("INSERT INTO employees(name,department,designation,basic_salary,email,phone,join_date) VALUES('Carol Davis','HR','HR Executive',55000,'carol@company.com','9800000003','2023-03-20')");
            stmt.execute("INSERT INTO employees(name,department,designation,basic_salary,email,phone,join_date) VALUES('David Lee','Finance','Accountant',60000,'david@company.com','9800000004','2020-11-05')");
            stmt.close();
        }
        rs.close(); check.close();
    }
}
