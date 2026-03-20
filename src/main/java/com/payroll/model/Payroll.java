package com.payroll.model;

public class Payroll {
    private int payrollId;
    private int employeeId;
    private String employeeName;
    private String department;
    private String payrollMonth;
    private double basicSalary;
    private double allowances;
    private double overtimePay;
    private double grossSalary;
    private double tax;
    private double pf;
    private double insurance;
    private double deductions;
    private double netSalary;

    public Payroll() {}

    // Getters and Setters
    public int getPayrollId() { return payrollId; }
    public void setPayrollId(int id) { this.payrollId = id; }
    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int id) { this.employeeId = id; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String name) { this.employeeName = name; }
    public String getDepartment() { return department; }
    public void setDepartment(String dept) { this.department = dept; }
    public String getPayrollMonth() { return payrollMonth; }
    public void setPayrollMonth(String month) { this.payrollMonth = month; }
    public double getBasicSalary() { return basicSalary; }
    public void setBasicSalary(double sal) { this.basicSalary = sal; }
    public double getAllowances() { return allowances; }
    public void setAllowances(double a) { this.allowances = a; }
    public double getOvertimePay() { return overtimePay; }
    public void setOvertimePay(double op) { this.overtimePay = op; }
    public double getGrossSalary() { return grossSalary; }
    public void setGrossSalary(double gs) { this.grossSalary = gs; }
    public double getTax() { return tax; }
    public void setTax(double tax) { this.tax = tax; }
    public double getPf() { return pf; }
    public void setPf(double pf) { this.pf = pf; }
    public double getInsurance() { return insurance; }
    public void setInsurance(double ins) { this.insurance = ins; }
    public double getDeductions() { return deductions; }
    public void setDeductions(double d) { this.deductions = d; }
    public double getNetSalary() { return netSalary; }
    public void setNetSalary(double ns) { this.netSalary = ns; }

    public void calculate(double basicSalary, double overtimePay, int workingDays) {
        this.basicSalary = basicSalary;
        this.overtimePay = overtimePay;

        // HRA = 40% of basic, TA = 10% of basic
        this.allowances = (basicSalary * 0.40) + (basicSalary * 0.10);

        // Adjust for actual working days (assuming 26 working days/month)
        double adjustedBasic = basicSalary * (workingDays / 26.0);
        double adjustedAllowances = allowances * (workingDays / 26.0);

        this.grossSalary = adjustedBasic + adjustedAllowances + overtimePay;

        // Deductions
        this.tax = grossSalary * 0.10;           // 10% income tax
        this.pf = basicSalary * 0.12;            // 12% PF on basic
        this.insurance = basicSalary * 0.02;     // 2% insurance
        this.deductions = tax + pf + insurance;
        this.netSalary = grossSalary - deductions;
    }
}
