package com.payroll.model;

public class Attendance {
    private int attendanceId;
    private int employeeId;
    private String employeeName;
    private String attendanceMonth;
    private int workingDays;
    private double overtimeHours;
    private int leaveDays;

    public Attendance() {}

    public Attendance(int attendanceId, int employeeId, String employeeName,
                      String attendanceMonth, int workingDays, double overtimeHours, int leaveDays) {
        this.attendanceId = attendanceId;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.attendanceMonth = attendanceMonth;
        this.workingDays = workingDays;
        this.overtimeHours = overtimeHours;
        this.leaveDays = leaveDays;
    }

    public int getAttendanceId() { return attendanceId; }
    public void setAttendanceId(int id) { this.attendanceId = id; }
    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int id) { this.employeeId = id; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String name) { this.employeeName = name; }
    public String getAttendanceMonth() { return attendanceMonth; }
    public void setAttendanceMonth(String month) { this.attendanceMonth = month; }
    public int getWorkingDays() { return workingDays; }
    public void setWorkingDays(int days) { this.workingDays = days; }
    public double getOvertimeHours() { return overtimeHours; }
    public void setOvertimeHours(double hours) { this.overtimeHours = hours; }
    public int getLeaveDays() { return leaveDays; }
    public void setLeaveDays(int days) { this.leaveDays = days; }

    public double calculateOvertimePay(double basicSalary) {
        double dailyRate = basicSalary / 26.0;
        double hourlyRate = dailyRate / 8.0;
        return overtimeHours * hourlyRate * 1.5;
    }
}
