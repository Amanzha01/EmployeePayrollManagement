package com.payroll.view;

import com.payroll.controller.*;
import com.payroll.model.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class ReportView {
    private final User currentUser;
    private final PayrollController payCtrl = new PayrollController();
    private final EmployeeController empCtrl = new EmployeeController();

    public ReportView(User user) { this.currentUser = user; }

    public ScrollPane build() {
        VBox root = new VBox(0);
        root.setStyle("-fx-background-color: #f0f2f5;");

        HBox header = new HBox();
        header.getStyleClass().add("page-header");
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(3);
        Label title = new Label("📊 Reports");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Payroll summaries and analytics");
        sub.getStyleClass().add("page-subtitle");
        titleBox.getChildren().addAll(title, sub);
        header.getChildren().add(titleBox);

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        // Month filter
        ComboBox<String> monthFilter = new ComboBox<>();
        monthFilter.getStyleClass().add("combo-box");
        for (int i = 0; i < 6; i++)
            monthFilter.getItems().add(LocalDate.now().minusMonths(i).format(DateTimeFormatter.ofPattern("yyyy-MM")));
        String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        monthFilter.setValue(currentMonth);

        HBox filterRow = new HBox(12);
        filterRow.setAlignment(Pos.CENTER_LEFT);
        Label filterLbl = new Label("Select Month:");
        filterLbl.getStyleClass().add("form-label");
        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.getStyleClass().add("btn-primary");

        VBox reportContainer = new VBox(20);
        Runnable loadReports = () -> {
            reportContainer.getChildren().clear();
            String month = monthFilter.getValue();
            List<Payroll> payrolls = payCtrl.getPayrollByMonth(month);
            reportContainer.getChildren().addAll(
                buildSummaryCards(payrolls, month),
                buildDeptReport(payrolls),
                buildDetailedTable(payrolls)
            );
        };
        refreshBtn.setOnAction(e -> loadReports.run());
        monthFilter.setOnAction(e -> loadReports.run());

        filterRow.getChildren().addAll(filterLbl, monthFilter, refreshBtn);
        content.getChildren().addAll(filterRow, reportContainer);
        loadReports.run();

        root.getChildren().addAll(header, content);

        ScrollPane sp = new ScrollPane(root);
        sp.setFitToWidth(true);
        sp.getStyleClass().add("scroll-pane");
        return sp;
    }

    private HBox buildSummaryCards(List<Payroll> payrolls, String month) {
        double totalGross = payrolls.stream().mapToDouble(Payroll::getGrossSalary).sum();
        double totalDed = payrolls.stream().mapToDouble(Payroll::getDeductions).sum();
        double totalNet = payrolls.stream().mapToDouble(Payroll::getNetSalary).sum();
        double totalTax = payrolls.stream().mapToDouble(Payroll::getTax).sum();

        HBox row = new HBox(16);
        row.getChildren().addAll(
            statCard("👥 Employees Paid", String.valueOf(payrolls.size()), "#1a237e"),
            statCard("📈 Total Gross", fmt(totalGross), "#0277bd"),
            statCard("📉 Total Deductions", fmt(totalDed), "#c62828"),
            statCard("💰 Total Net Payout", fmt(totalNet), "#2e7d32"),
            statCard("🏛 Total Tax Collected", fmt(totalTax), "#6a1b9a")
        );
        for (javafx.scene.Node n : row.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);
        return row;
    }

    private VBox buildDeptReport(List<Payroll> payrolls) {
        VBox card = new VBox(12);
        card.getStyleClass().add("content-card");
        Label title = new Label("Department-wise Summary");
        title.getStyleClass().add("section-title");

        TableView<String[]> table = new TableView<>();
        table.getStyleClass().add("table-view");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(200);

        TableColumn<String[], String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue()[0]));
        TableColumn<String[], String> empCol = new TableColumn<>("Employees");
        empCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue()[1]));
        TableColumn<String[], String> grossCol = new TableColumn<>("Total Gross");
        grossCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue()[2]));
        TableColumn<String[], String> netCol = new TableColumn<>("Total Net");
        netCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue()[3]));
        TableColumn<String[], String> avgCol = new TableColumn<>("Avg Net Salary");
        avgCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue()[4]));

        table.getColumns().addAll(deptCol, empCol, grossCol, netCol, avgCol);

        Map<String, List<Payroll>> byDept = payrolls.stream()
            .collect(Collectors.groupingBy(Payroll::getDepartment));

        ObservableList<String[]> rows = FXCollections.observableArrayList();
        byDept.forEach((dept, list) -> {
            double gross = list.stream().mapToDouble(Payroll::getGrossSalary).sum();
            double net = list.stream().mapToDouble(Payroll::getNetSalary).sum();
            double avg = net / list.size();
            rows.add(new String[]{dept, String.valueOf(list.size()), fmt(gross), fmt(net), fmt(avg)});
        });
        table.setItems(rows);

        card.getChildren().addAll(title, table);
        return card;
    }

    private VBox buildDetailedTable(List<Payroll> payrolls) {
        VBox card = new VBox(12);
        card.getStyleClass().add("content-card");
        Label title = new Label("Detailed Employee Payroll Report");
        title.getStyleClass().add("section-title");

        TableView<Payroll> table = new TableView<>();
        table.getStyleClass().add("table-view");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(280);

        table.getColumns().addAll(
            pcol("Employee", p -> p.getEmployeeName(), 150),
            pcol("Dept.", p -> p.getDepartment(), 110),
            pcol("Basic", p -> fmt(p.getBasicSalary()), 110),
            pcol("Allowances", p -> fmt(p.getAllowances()), 110),
            pcol("OT", p -> fmt(p.getOvertimePay()), 90),
            pcol("Gross", p -> fmt(p.getGrossSalary()), 110),
            pcol("Tax", p -> fmt(p.getTax()), 90),
            pcol("PF", p -> fmt(p.getPf()), 90),
            pcol("Net Salary", p -> fmt(p.getNetSalary()), 120)
        );
        table.setItems(FXCollections.observableArrayList(payrolls));

        card.getChildren().addAll(title, table);
        return card;
    }

    private VBox statCard(String label, String value, String color) {
        VBox card = new VBox(6);
        card.getStyleClass().add("stat-card");
        Label lbl = new Label(label);
        lbl.getStyleClass().add("card-label");
        lbl.setWrapText(true);
        Label val = new Label(value);
        val.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        val.setWrapText(true);
        card.getChildren().addAll(lbl, val);
        return card;
    }

    private TableColumn<Payroll, String> pcol(String name, java.util.function.Function<Payroll,String> f, double w) {
        TableColumn<Payroll, String> c = new TableColumn<>(name);
        c.setCellValueFactory(cv -> new SimpleStringProperty(f.apply(cv.getValue())));
        c.setPrefWidth(w);
        return c;
    }

    private String fmt(double v) { return String.format("Rs. %,.2f", v); }
}
