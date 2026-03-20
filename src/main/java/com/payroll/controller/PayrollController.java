package com.payroll.controller;

import com.payroll.database.DatabaseManager;
import com.payroll.model.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PayrollController {
    private final Connection conn;
    private final EmployeeController empCtrl;
    private final AttendanceController attCtrl;

    public PayrollController() {
        this.conn = DatabaseManager.getInstance().getConnection();
        this.empCtrl = new EmployeeController();
        this.attCtrl = new AttendanceController();
    }

    public List<Payroll> getAllPayroll() {
        List<Payroll> list = new ArrayList<>();
        try {
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT p.*, e.name, e.department, e.basic_salary FROM payroll p JOIN employees e ON p.employee_id=e.employee_id ORDER BY p.payroll_month DESC");
            while (rs.next()) list.add(mapPayroll(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Payroll> getPayrollByMonth(String month) {
        List<Payroll> list = new ArrayList<>();
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT p.*, e.name, e.department, e.basic_salary FROM payroll p JOIN employees e ON p.employee_id=e.employee_id WHERE p.payroll_month=?");
            ps.setString(1, month);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapPayroll(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Payroll processPayroll(int employeeId, String month) {
        Employee emp = empCtrl.getEmployeeById(employeeId);
        if (emp == null) return null;

        Attendance att = attCtrl.getAttendanceByEmployeeMonth(employeeId, month);
        int workingDays = (att != null) ? att.getWorkingDays() : 26;
        double overtimeHours = (att != null) ? att.getOvertimeHours() : 0;

        Payroll payroll = new Payroll();
        payroll.setEmployeeId(employeeId);
        payroll.setEmployeeName(emp.getName());
        payroll.setDepartment(emp.getDepartment());
        payroll.setPayrollMonth(month);

        double overtimePay = 0;
        if (att != null) {
            overtimePay = att.calculateOvertimePay(emp.getBasicSalary());
        }
        payroll.calculate(emp.getBasicSalary(), overtimePay, workingDays);

        try {
            // Check if payroll already exists
            PreparedStatement check = conn.prepareStatement(
                "SELECT payroll_id FROM payroll WHERE employee_id=? AND payroll_month=?");
            check.setInt(1, employeeId);
            check.setString(2, month);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                int existingId = rs.getInt("payroll_id");
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE payroll SET gross_salary=?,deductions=?,net_salary=?,allowances=?,overtime_pay=?,tax=?,pf=?,insurance=? WHERE payroll_id=?");
                ps.setDouble(1, payroll.getGrossSalary());
                ps.setDouble(2, payroll.getDeductions());
                ps.setDouble(3, payroll.getNetSalary());
                ps.setDouble(4, payroll.getAllowances());
                ps.setDouble(5, payroll.getOvertimePay());
                ps.setDouble(6, payroll.getTax());
                ps.setDouble(7, payroll.getPf());
                ps.setDouble(8, payroll.getInsurance());
                ps.setInt(9, existingId);
                ps.executeUpdate();
                payroll.setPayrollId(existingId);
            } else {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO payroll(employee_id,payroll_month,gross_salary,deductions,net_salary,allowances,overtime_pay,tax,pf,insurance) VALUES(?,?,?,?,?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS);
                ps.setInt(1, employeeId);
                ps.setString(2, month);
                ps.setDouble(3, payroll.getGrossSalary());
                ps.setDouble(4, payroll.getDeductions());
                ps.setDouble(5, payroll.getNetSalary());
                ps.setDouble(6, payroll.getAllowances());
                ps.setDouble(7, payroll.getOvertimePay());
                ps.setDouble(8, payroll.getTax());
                ps.setDouble(9, payroll.getPf());
                ps.setDouble(10, payroll.getInsurance());
                ps.executeUpdate();
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) payroll.setPayrollId(keys.getInt(1));
            }

            // Generate payslip
            generatePayslip(payroll.getPayrollId());

        } catch (SQLException e) { e.printStackTrace(); return null; }
        return payroll;
    }

    public List<Payroll> processMonthlyPayroll(String month) {
        List<Employee> employees = empCtrl.getAllEmployees();
        List<Payroll> results = new ArrayList<>();
        for (Employee emp : employees) {
            Payroll p = processPayroll(emp.getEmployeeId(), month);
            if (p != null) results.add(p);
        }
        return results;
    }

    private void generatePayslip(int payrollId) throws SQLException {
        PreparedStatement check = conn.prepareStatement(
            "SELECT payslip_id FROM payslip WHERE payroll_id=?");
        check.setInt(1, payrollId);
        ResultSet rs = check.executeQuery();
        if (!rs.next()) {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO payslip(payroll_id, issue_date) VALUES(?,?)");
            ps.setInt(1, payrollId);
            ps.setString(2, LocalDate.now().toString());
            ps.executeUpdate();
        }
    }

    public Payroll getPayrollByEmployeeMonth(int empId, String month) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT p.*, e.name, e.department, e.basic_salary FROM payroll p JOIN employees e ON p.employee_id=e.employee_id WHERE p.employee_id=? AND p.payroll_month=?");
            ps.setInt(1, empId);
            ps.setString(2, month);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapPayroll(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public double getTotalPayrollByMonth(String month) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT SUM(net_salary) FROM payroll WHERE payroll_month=?");
            ps.setString(1, month);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private Payroll mapPayroll(ResultSet rs) throws SQLException {
        Payroll p = new Payroll();
        p.setPayrollId(rs.getInt("payroll_id"));
        p.setEmployeeId(rs.getInt("employee_id"));
        p.setEmployeeName(rs.getString("name"));
        p.setDepartment(rs.getString("department"));
        p.setPayrollMonth(rs.getString("payroll_month"));
        p.setBasicSalary(rs.getDouble("basic_salary"));
        p.setGrossSalary(rs.getDouble("gross_salary"));
        p.setDeductions(rs.getDouble("deductions"));
        p.setNetSalary(rs.getDouble("net_salary"));
        p.setAllowances(rs.getDouble("allowances"));
        p.setOvertimePay(rs.getDouble("overtime_pay"));
        p.setTax(rs.getDouble("tax"));
        p.setPf(rs.getDouble("pf"));
        p.setInsurance(rs.getDouble("insurance"));
        return p;
    }
}
