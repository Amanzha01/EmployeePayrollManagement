package com.payroll.view;

import com.payroll.controller.*;
import com.payroll.model.*;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardView {
    private final User currentUser;
    private final EmployeeController empCtrl = new EmployeeController();
    private final PayrollController payCtrl = new PayrollController();
    private final AttendanceController attCtrl = new AttendanceController();

    public DashboardView(User user) { this.currentUser = user; }

    public ScrollPane build() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(25));
        content.setStyle("-fx-background-color: #f0f2f5;");

        // Header
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(10);
        VBox titleBox = new VBox(3);
        Label title = new Label("Dashboard");
        title.getStyleClass().add("page-title");
        String month = LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM yyyy"));
        Label subtitle = new Label("Overview for " + month + "  •  Welcome, " + currentUser.getUsername());
        subtitle.getStyleClass().add("page-subtitle");
        titleBox.getChildren().addAll(title, subtitle);
        header.getChildren().add(titleBox);

        // Stats
        List<Employee> employees = empCtrl.getAllEmployees();
        String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        List<Payroll> payrolls = payCtrl.getPayrollByMonth(currentMonth);
        List<Attendance> attendance = attCtrl.getAttendanceByMonth(currentMonth);
        double totalPayroll = payCtrl.getTotalPayrollByMonth(currentMonth);

        HBox statsRow = new HBox(16);
        statsRow.setAlignment(Pos.CENTER_LEFT);
        statsRow.getChildren().addAll(
            buildStatCard("👥", String.valueOf(employees.size()), "Total Employees", "#1a237e"),
            buildStatCard("✅", String.valueOf(payrolls.size()), "Payroll Processed", "#2e7d32"),
            buildStatCard("📅", String.valueOf(attendance.size()), "Attendance Records", "#e65100"),
            buildStatCard("💰", formatCurrency(totalPayroll), "Total Payout", "#4a148c")
        );

        // Recent payroll table
        VBox recentBox = new VBox(12);
        recentBox.getStyleClass().add("content-card");

        Label recentTitle = new Label("Recent Payroll Records");
        recentTitle.getStyleClass().add("section-title");

        TableView<Payroll> table = buildPayrollTable(payrolls);
        table.setPrefHeight(280);

        recentBox.getChildren().addAll(recentTitle, table);

        // Employee list
        VBox empBox = new VBox(12);
        empBox.getStyleClass().add("content-card");
        Label empTitle = new Label("Employee Overview");
        empTitle.getStyleClass().add("section-title");
        TableView<Employee> empTable = buildEmployeeTable(employees);
        empTable.setPrefHeight(220);
        empBox.getChildren().addAll(empTitle, empTable);

        content.getChildren().addAll(header, statsRow, recentBox, empBox);

        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        sp.getStyleClass().add("scroll-pane");
        return sp;
    }

    private VBox buildStatCard(String icon, String value, String label, String color) {
        VBox card = new VBox(6);
        card.getStyleClass().add("stat-card");
        card.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(card, Priority.ALWAYS);

        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 24px;");
        Label valLbl = new Label(value);
        valLbl.getStyleClass().add("card-value");
        valLbl.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 24px; -fx-font-weight: bold;");
        Label lblLbl = new Label(label);
        lblLbl.getStyleClass().add("card-label");

        card.getChildren().addAll(iconLbl, valLbl, lblLbl);
        return card;
    }

    private TableView<Payroll> buildPayrollTable(List<Payroll> data) {
        TableView<Payroll> table = new TableView<>();
        table.getStyleClass().add("table-view");

        TableColumn<Payroll, String> nameCol = new TableColumn<>("Employee");
        nameCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getEmployeeName()));
        nameCol.setPrefWidth(160);

        TableColumn<Payroll, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getDepartment()));
        deptCol.setPrefWidth(130);

        TableColumn<Payroll, String> monthCol = new TableColumn<>("Month");
        monthCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getPayrollMonth()));
        monthCol.setPrefWidth(100);

        TableColumn<Payroll, String> grossCol = new TableColumn<>("Gross Salary");
        grossCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(formatCurrency(c.getValue().getGrossSalary())));
        grossCol.setPrefWidth(130);

        TableColumn<Payroll, String> dedCol = new TableColumn<>("Deductions");
        dedCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(formatCurrency(c.getValue().getDeductions())));
        dedCol.setPrefWidth(120);

        TableColumn<Payroll, String> netCol = new TableColumn<>("Net Salary");
        netCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(formatCurrency(c.getValue().getNetSalary())));
        netCol.setPrefWidth(130);
        netCol.setStyle("-fx-text-fill: #2e7d32; -fx-font-weight: bold;");

        table.getColumns().addAll(nameCol, deptCol, monthCol, grossCol, dedCol, netCol);
        table.getItems().addAll(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        return table;
    }

    private TableView<Employee> buildEmployeeTable(List<Employee> data) {
        TableView<Employee> table = new TableView<>();
        table.getStyleClass().add("table-view");

        TableColumn<Employee, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getName()));

        TableColumn<Employee, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getDepartment()));

        TableColumn<Employee, String> desigCol = new TableColumn<>("Designation");
        desigCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getDesignation()));

        TableColumn<Employee, String> salCol = new TableColumn<>("Basic Salary");
        salCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(formatCurrency(c.getValue().getBasicSalary())));

        table.getColumns().addAll(nameCol, deptCol, desigCol, salCol);
        table.getItems().addAll(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        return table;
    }

    private String formatCurrency(double amount) {
        return String.format("Rs. %,.2f", amount);
    }
}
