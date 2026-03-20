package com.payroll.view;

import com.payroll.controller.*;
import com.payroll.model.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PayrollView {
    private final User currentUser;
    private final PayrollController controller = new PayrollController();
    private final EmployeeController empCtrl = new EmployeeController();
    private TableView<Payroll> table;
    private ObservableList<Payroll> data;
    private ComboBox<String> monthFilter;

    public PayrollView(User user) { this.currentUser = user; }

    public VBox build() {
        VBox root = new VBox(0);
        root.setStyle("-fx-background-color: #f0f2f5;");

        HBox header = new HBox(15);
        header.getStyleClass().add("page-header");
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(3);
        Label title = new Label("💰 Payroll Processing");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Process salaries and generate payslips");
        sub.getStyleClass().add("page-subtitle");
        titleBox.getChildren().addAll(title, sub);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button processAllBtn = new Button("⚡ Process All (This Month)");
        processAllBtn.getStyleClass().add("btn-success");
        processAllBtn.setOnAction(e -> processMonthly());

        Button processSingleBtn = new Button("+ Process Single");
        processSingleBtn.getStyleClass().add("btn-primary");
        processSingleBtn.setOnAction(e -> openProcessDialog());

        HBox btnBox = new HBox(10, processSingleBtn, processAllBtn);
        header.getChildren().addAll(titleBox, spacer, btnBox);

        VBox content = new VBox(16);
        content.setPadding(new Insets(20));

        // Filter row
        HBox filterRow = new HBox(12);
        filterRow.setAlignment(Pos.CENTER_LEFT);
        monthFilter = new ComboBox<>();
        monthFilter.setPromptText("Filter by Month");
        monthFilter.getStyleClass().add("combo-box");
        for (int i = 0; i < 12; i++)
            monthFilter.getItems().add(LocalDate.now().minusMonths(i).format(DateTimeFormatter.ofPattern("yyyy-MM")));
        monthFilter.getItems().add(0, "All Months");
        monthFilter.setValue(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM")));
        monthFilter.setOnAction(e -> loadData());

        // Summary label
        Label summaryLbl = new Label();
        summaryLbl.getStyleClass().add("info-text");
        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);
        filterRow.getChildren().addAll(monthFilter, spacer2, summaryLbl);

        VBox tableCard = new VBox(12);
        tableCard.getStyleClass().add("content-card");
        table = buildTable();
        tableCard.getChildren().add(table);
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        content.getChildren().addAll(filterRow, tableCard);
        VBox.setVgrow(content, Priority.ALWAYS);
        root.getChildren().addAll(header, content);

        loadData();
        return root;
    }

    private TableView<Payroll> buildTable() {
        TableView<Payroll> t = new TableView<>();
        t.getStyleClass().add("table-view");
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        t.getColumns().addAll(
            col("Employee", p -> p.getEmployeeName(), 150),
            col("Department", p -> p.getDepartment(), 120),
            col("Month", p -> p.getPayrollMonth(), 90),
            col("Basic Salary", p -> fmt(p.getBasicSalary()), 120),
            col("Allowances", p -> fmt(p.getAllowances()), 110),
            col("OT Pay", p -> fmt(p.getOvertimePay()), 90),
            col("Gross Salary", p -> fmt(p.getGrossSalary()), 120),
            col("Deductions", p -> fmt(p.getDeductions()), 110),
            col("Net Salary", p -> fmt(p.getNetSalary()), 120)
        );

        TableColumn<Payroll, Void> actCol = new TableColumn<>("Payslip");
        actCol.setPrefWidth(100);
        actCol.setCellFactory(c -> new TableCell<>() {
            final Button viewBtn = new Button("📄 View");
            { viewBtn.getStyleClass().add("btn-primary");
              viewBtn.setStyle("-fx-font-size: 11px; -fx-padding: 5 12 5 12;"); }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                Payroll p = getTableView().getItems().get(getIndex());
                viewBtn.setOnAction(e -> showPayslip(p));
                setGraphic(viewBtn);
            }
        });
        t.getColumns().add(actCol);
        return t;
    }

    private TableColumn<Payroll, String> col(String name, java.util.function.Function<Payroll,String> f, double w) {
        TableColumn<Payroll, String> c = new TableColumn<>(name);
        c.setCellValueFactory(cv -> new SimpleStringProperty(f.apply(cv.getValue())));
        c.setPrefWidth(w);
        return c;
    }

    private void loadData() {
        String sel = monthFilter.getValue();
        List<Payroll> list = (sel == null || sel.equals("All Months"))
            ? controller.getAllPayroll()
            : controller.getPayrollByMonth(sel);
        data = FXCollections.observableArrayList(list);
        table.setItems(data);
    }

    private void processMonthly() {
        String month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Process Payroll");
        confirm.setHeaderText("Process Monthly Payroll");
        confirm.setContentText("Process payroll for all employees for " + month + "?");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                List<Payroll> results = controller.processMonthlyPayroll(month);
                loadData();
                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setTitle("Success");
                info.setHeaderText("Payroll Processed");
                info.setContentText("Successfully processed payroll for " + results.size() + " employees.");
                info.showAndWait();
            }
        });
    }

    private void openProcessDialog() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Process Payroll");
        dialog.setResizable(false);

        VBox form = new VBox(14);
        form.setPadding(new Insets(25));
        form.setPrefWidth(360);

        Label dlgTitle = new Label("Process Single Payroll");
        dlgTitle.getStyleClass().add("section-title");

        ComboBox<Employee> empCombo = new ComboBox<>();
        empCombo.getStyleClass().add("combo-box");
        empCombo.getItems().addAll(empCtrl.getAllEmployees());
        empCombo.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> monthCombo = new ComboBox<>();
        monthCombo.getStyleClass().add("combo-box");
        for (int i = 0; i < 12; i++)
            monthCombo.getItems().add(LocalDate.now().minusMonths(i).format(DateTimeFormatter.ofPattern("yyyy-MM")));
        monthCombo.setValue(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM")));
        monthCombo.setMaxWidth(Double.MAX_VALUE);

        Label errLbl = new Label();
        errLbl.getStyleClass().add("error-label");

        Button processBtn = new Button("Process Payroll");
        processBtn.getStyleClass().add("btn-success");
        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("btn-secondary");
        cancelBtn.setOnAction(e -> dialog.close());

        processBtn.setOnAction(e -> {
            if (empCombo.getValue() == null) { errLbl.setText("Select an employee."); return; }
            Payroll p = controller.processPayroll(empCombo.getValue().getEmployeeId(), monthCombo.getValue());
            if (p != null) {
                loadData();
                dialog.close();
                showPayslip(p);
            } else errLbl.setText("Failed to process payroll.");
        });

        HBox btns = new HBox(10, processBtn, cancelBtn);
        btns.setAlignment(Pos.CENTER_RIGHT);

        form.getChildren().addAll(dlgTitle, lbl("Employee", empCombo), lbl("Month", monthCombo), errLbl, btns);
        Scene scene = new Scene(form);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private void showPayslip(Payroll p) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Payslip - " + p.getEmployeeName());
        dialog.setResizable(false);

        VBox root = new VBox(0);
        root.setPrefWidth(480);

        // Header
        VBox headerBox = new VBox(4);
        headerBox.getStyleClass().add("payslip-header");
        headerBox.setAlignment(Pos.CENTER);
        Label companyLbl = new Label("🏢  ARC Education Consultancy Pvt. Ltd.");
        companyLbl.getStyleClass().add("payslip-title");
        Label addressLbl = new Label("5th Floor Bajra Complex, New Plaza,Kathmandu, Nepal  |  arc.consultancy22.com");
        addressLbl.getStyleClass().add("payslip-company");
        Label slipTitle = new Label("SALARY SLIP");
        slipTitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #90caf9; -fx-font-weight: bold; -fx-padding: 5 0 0 0;");
        headerBox.getChildren().addAll(companyLbl, addressLbl, slipTitle);

        // Employee info
        VBox infoSection = new VBox(8);
        infoSection.setPadding(new Insets(16, 20, 12, 20));
        infoSection.setStyle("-fx-background-color: #f5f5f5; -fx-border-color: transparent transparent #e0e0e0 transparent; -fx-border-width: 0 0 1 0;");

        GridPane infoGrid = new GridPane();
        infoGrid.setHgap(30);
        infoGrid.setVgap(6);
        addInfoRow(infoGrid, 0, "Employee", p.getEmployeeName(), "Month", p.getPayrollMonth());
        addInfoRow(infoGrid, 1, "Department", p.getDepartment(), "Issue Date", LocalDate.now().toString());
        infoSection.getChildren().add(infoGrid);

        // Earnings section
        VBox earningsBox = new VBox(6);
        earningsBox.setPadding(new Insets(12, 20, 8, 20));
        Label earnTitle = new Label("EARNINGS");
        earnTitle.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #9e9e9e;");
        earningsBox.getChildren().addAll(earnTitle,
            payslipRow("Basic Salary", fmt(p.getBasicSalary()), false),
            payslipRow("HRA + Transport Allowance", fmt(p.getAllowances()), false),
            payslipRow("Overtime Pay", fmt(p.getOvertimePay()), false),
            separator(),
            payslipRow("Gross Salary", fmt(p.getGrossSalary()), true)
        );

        // Deductions section
        VBox dedBox = new VBox(6);
        dedBox.setPadding(new Insets(8, 20, 8, 20));
        dedBox.setStyle("-fx-border-color: transparent transparent #e0e0e0 transparent; -fx-border-width: 0 0 1 0;");
        Label dedTitle = new Label("DEDUCTIONS");
        dedTitle.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #9e9e9e;");
        dedBox.getChildren().addAll(dedTitle,
            payslipRow("Income Tax (10%)", fmt(p.getTax()), false),
            payslipRow("Provident Fund (12%)", fmt(p.getPf()), false),
            payslipRow("Insurance (2%)", fmt(p.getInsurance()), false),
            separator(),
            payslipRow("Total Deductions", fmt(p.getDeductions()), true)
        );

        // Net salary
        HBox netBox = new HBox();
        netBox.setAlignment(Pos.CENTER);
        netBox.setPadding(new Insets(16, 20, 16, 20));
        netBox.setStyle("-fx-background-color: #e8eaf6; -fx-border-radius: 0 0 8 8;");
        Label netLabel = new Label("NET SALARY");
        netLabel.getStyleClass().add("payslip-net-label");
        Region sp2 = new Region();
        HBox.setHgrow(sp2, Priority.ALWAYS);
        Label netValue = new Label(fmt(p.getNetSalary()));
        netValue.getStyleClass().add("payslip-net-value");
        netBox.getChildren().addAll(netLabel, sp2, netValue);

        // Close button
        Button closeBtn = new Button("Close");
        closeBtn.getStyleClass().add("btn-secondary");
        closeBtn.setOnAction(e -> dialog.close());
        HBox btnRow = new HBox(closeBtn);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(12, 20, 16, 20));

        root.getChildren().addAll(headerBox, infoSection, earningsBox, dedBox, netBox, btnRow);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private void addInfoRow(GridPane grid, int row, String l1, String v1, String l2, String v2) {
        Label lbl1 = new Label(l1 + ":"); lbl1.getStyleClass().add("payslip-row-label");
        Label val1 = new Label(v1); val1.getStyleClass().add("payslip-row-value");
        Label lbl2 = new Label(l2 + ":"); lbl2.getStyleClass().add("payslip-row-label");
        Label val2 = new Label(v2); val2.getStyleClass().add("payslip-row-value");
        grid.add(lbl1, 0, row); grid.add(val1, 1, row);
        grid.add(lbl2, 2, row); grid.add(val2, 3, row);
    }

    private HBox payslipRow(String label, String value, boolean bold) {
        HBox row = new HBox();
        Label l = new Label(label); l.getStyleClass().add("payslip-row-label");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Label v = new Label(value); v.getStyleClass().add("payslip-row-value");
        if (bold) { l.setStyle("-fx-font-weight: bold; -fx-text-fill: #263238;"); }
        row.getChildren().addAll(l, sp, v);
        return row;
    }

    private Separator separator() {
        Separator s = new Separator();
        s.setStyle("-fx-border-color: #e0e0e0;");
        return s;
    }

    private VBox lbl(String text, javafx.scene.Node node) {
        Label l = new Label(text); l.getStyleClass().add("form-label");
        return new VBox(4, l, node);
    }

    private String fmt(double val) { return String.format("Rs. %,.2f", val); }
}
