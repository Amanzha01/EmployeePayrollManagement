package com.payroll.controller;

import com.payroll.database.DatabaseManager;
import com.payroll.model.Attendance;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AttendanceController {
    private final Connection conn;

    public AttendanceController() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    public List<Attendance> getAllAttendance() {
        List<Attendance> list = new ArrayList<>();
        try {
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT a.*, e.name FROM attendance a JOIN employees e ON a.employee_id=e.employee_id ORDER BY a.attendance_month DESC");
            while (rs.next()) list.add(mapAttendance(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Attendance> getAttendanceByMonth(String month) {
        List<Attendance> list = new ArrayList<>();
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT a.*, e.name FROM attendance a JOIN employees e ON a.employee_id=e.employee_id WHERE a.attendance_month=?");
            ps.setString(1, month);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapAttendance(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Attendance getAttendanceByEmployeeMonth(int empId, String month) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT a.*, e.name FROM attendance a JOIN employees e ON a.employee_id=e.employee_id WHERE a.employee_id=? AND a.attendance_month=?");
            ps.setInt(1, empId);
            ps.setString(2, month);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapAttendance(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean saveAttendance(Attendance att) {
        try {
            Attendance existing = getAttendanceByEmployeeMonth(att.getEmployeeId(), att.getAttendanceMonth());
            if (existing != null) {
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE attendance SET working_days=?,overtime_hours=?,leave_days=? WHERE attendance_id=?");
                ps.setInt(1, att.getWorkingDays());
                ps.setDouble(2, att.getOvertimeHours());
                ps.setInt(3, att.getLeaveDays());
                ps.setInt(4, existing.getAttendanceId());
                return ps.executeUpdate() > 0;
            } else {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO attendance(employee_id,attendance_month,working_days,overtime_hours,leave_days) VALUES(?,?,?,?,?)");
                ps.setInt(1, att.getEmployeeId());
                ps.setString(2, att.getAttendanceMonth());
                ps.setInt(3, att.getWorkingDays());
                ps.setDouble(4, att.getOvertimeHours());
                ps.setInt(5, att.getLeaveDays());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteAttendance(int id) {
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM attendance WHERE attendance_id=?");
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private Attendance mapAttendance(ResultSet rs) throws SQLException {
        return new Attendance(
            rs.getInt("attendance_id"), rs.getInt("employee_id"),
            rs.getString("name"), rs.getString("attendance_month"),
            rs.getInt("working_days"), rs.getDouble("overtime_hours"),
            rs.getInt("leave_days")
        );
    }
}
