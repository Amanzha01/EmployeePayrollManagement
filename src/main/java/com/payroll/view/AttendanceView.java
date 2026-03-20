package com.payroll.view;

import com.payroll.controller.AttendanceController;
import com.payroll.controller.EmployeeController;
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

public class AttendanceView {
    private final User currentUser;
    private final AttendanceController controller = new AttendanceController();
    private final EmployeeController empCtrl = new EmployeeController();
    private TableView<Attendance> table;
    private ObservableList<Attendance> data;
    private ComboBox<String> monthFilter;

    public AttendanceView(User user) { this.currentUser = user; }

    public VBox build() {
        VBox root = new VBox(0);
        root.setStyle("-fx-background-color: #f0f2f5;");

        HBox header = new HBox(15);
        header.getStyleClass().add("page-header");
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(3);
        Label title = new Label("📅 Attendance Management");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Track and manage employee attendance records");
        sub.getStyleClass().add("page-subtitle");
        titleBox.getChildren().addAll(title, sub);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button addBtn = new Button("+ Record Attendance");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> openAttendanceDialog(null));
        header.getChildren().addAll(titleBox, spacer, addBtn);

        VBox content = new VBox(16);
        content.setPadding(new Insets(20));

        // Filter row
        HBox filterRow = new HBox(12);
        filterRow.setAlignment(Pos.CENTER_LEFT);
        monthFilter = new ComboBox<>();
        monthFilter.setPromptText("Filter by Month");
        monthFilter.getStyleClass().add("combo-box");
        // Generate last 12 months
        for (int i = 0; i < 12; i++) {
            monthFilter.getItems().add(
                LocalDate.now().minusMonths(i).format(DateTimeFormatter.ofPattern("yyyy-MM")));
        }
        monthFilter.getItems().add(0, "All Months");
        monthFilter.setValue("All Months");
        monthFilter.setOnAction(e -> loadData());

        filterRow.getChildren().add(monthFilter);

        VBox tableCard = new VBox(12);
        tableCard.getStyleClass().add("content-card");
        table = buildTable();
        loadData();
        tableCard.getChildren().add(table);
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        content.getChildren().addAll(filterRow, tableCard);
        VBox.setVgrow(content, Priority.ALWAYS);
        root.getChildren().addAll(header, content);
        return root;
    }

    private TableView<Attendance> buildTable() {
        TableView<Attendance> t = new TableView<>();
        t.getStyleClass().add("table-view");
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Attendance, String> empCol = new TableColumn<>("Employee");
        empCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmployeeName()));
        empCol.setPrefWidth(160);

        TableColumn<Attendance, String> monthCol = new TableColumn<>("Month");
        monthCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAttendanceMonth()));
        monthCol.setPrefWidth(100);

        TableColumn<Attendance, String> daysCol = new TableColumn<>("Working Days");
        daysCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getWorkingDays())));
        daysCol.setPrefWidth(110);

        TableColumn<Attendance, String> leaveCol = new TableColumn<>("Leave Days");
        leaveCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getLeaveDays())));
        leaveCol.setPrefWidth(100);

        TableColumn<Attendance, String> otCol = new TableColumn<>("Overtime Hrs");
        otCol.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.1f", c.getValue().getOvertimeHours())));
        otCol.setPrefWidth(110);

        TableColumn<Attendance, Void> actCol = new TableColumn<>("Actions");
        actCol.setPrefWidth(150);
        actCol.setCellFactory(c -> new TableCell<>() {
            final Button editBtn = new Button("Edit");
            final Button delBtn = new Button("Delete");
            { editBtn.getStyleClass().add("btn-warning"); delBtn.getStyleClass().add("btn-danger");
              editBtn.setStyle("-fx-font-size: 11px; -fx-padding: 4 10 4 10;");
              delBtn.setStyle("-fx-font-size: 11px; -fx-padding: 4 10 4 10;"); }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                Attendance att = getTableView().getItems().get(getIndex());
                editBtn.setOnAction(e -> openAttendanceDialog(att));
                delBtn.setOnAction(e -> {
                    controller.deleteAttendance(att.getAttendanceId());
                    loadData();
                });
                HBox box = new HBox(6, editBtn, delBtn);
                box.setAlignment(Pos.CENTER);
                setGraphic(box);
            }
        });

        t.getColumns().addAll(empCol, monthCol, daysCol, leaveCol, otCol, actCol);
        return t;
    }

    private void loadData() {
        String selected = monthFilter.getValue();
        List<Attendance> list;
        if (selected == null || selected.equals("All Months")) {
            list = controller.getAllAttendance();
        } else {
            list = controller.getAttendanceByMonth(selected);
        }
        data = FXCollections.observableArrayList(list);
        table.setItems(data);
    }

    private void openAttendanceDialog(Attendance existing) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(existing == null ? "Record Attendance" : "Edit Attendance");
        dialog.setResizable(false);

        VBox form = new VBox(14);
        form.setPadding(new Insets(25));
        form.setPrefWidth(380);

        Label dlgTitle = new Label(existing == null ? "Record Attendance" : "Edit Attendance");
        dlgTitle.getStyleClass().add("section-title");

        // Employee combo
        ComboBox<Employee> empCombo = new ComboBox<>();
        empCombo.getStyleClass().add("combo-box");
        empCombo.getItems().addAll(empCtrl.getAllEmployees());
        empCombo.setMaxWidth(Double.MAX_VALUE);
        if (existing != null) {
            empCombo.getItems().stream()
                .filter(e -> e.getEmployeeId() == existing.getEmployeeId())
                .findFirst().ifPresent(e -> empCombo.setValue(e));
            empCombo.setDisable(true);
        }

        // Month combo
        ComboBox<String> monthCombo = new ComboBox<>();
        monthCombo.getStyleClass().add("combo-box");
        for (int i = 0; i < 12; i++) {
            monthCombo.getItems().add(
                LocalDate.now().minusMonths(i).format(DateTimeFormatter.ofPattern("yyyy-MM")));
        }
        monthCombo.setMaxWidth(Double.MAX_VALUE);
        if (existing != null) monthCombo.setValue(existing.getAttendanceMonth());
        else monthCombo.setValue(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM")));

        TextField daysF = new TextField(existing != null ? String.valueOf(existing.getWorkingDays()) : "26");
        daysF.getStyleClass().add("text-field");
        TextField leaveF = new TextField(existing != null ? String.valueOf(existing.getLeaveDays()) : "0");
        leaveF.getStyleClass().add("text-field");
        TextField otF = new TextField(existing != null ? String.valueOf(existing.getOvertimeHours()) : "0");
        otF.getStyleClass().add("text-field");

        Label errLbl = new Label();
        errLbl.getStyleClass().add("error-label");

        Button saveBtn = new Button("Save");
        saveBtn.getStyleClass().add("btn-primary");
        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("btn-secondary");
        cancelBtn.setOnAction(e -> dialog.close());

        saveBtn.setOnAction(e -> {
            try {
                if (empCombo.getValue() == null) { errLbl.setText("Select employee."); return; }
                Attendance att = existing != null ? existing : new Attendance();
                att.setEmployeeId(empCombo.getValue().getEmployeeId());
                att.setAttendanceMonth(monthCombo.getValue());
                att.setWorkingDays(Integer.parseInt(daysF.getText().trim()));
                att.setLeaveDays(Integer.parseInt(leaveF.getText().trim()));
                att.setOvertimeHours(Double.parseDouble(otF.getText().trim()));
                boolean ok = controller.saveAttendance(att);
                if (ok) { loadData(); dialog.close(); }
                else errLbl.setText("Failed to save.");
            } catch (NumberFormatException ex) {
                errLbl.setText("Invalid input values.");
            }
        });

        HBox btns = new HBox(10, saveBtn, cancelBtn);
        btns.setAlignment(Pos.CENTER_RIGHT);

        form.getChildren().addAll(dlgTitle,
            lbl("Employee", empCombo), lbl("Month", monthCombo),
            lbl("Working Days", daysF), lbl("Leave Days", leaveF),
            lbl("Overtime Hours", otF), errLbl, btns);

        Scene scene = new Scene(form);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private VBox lbl(String text, javafx.scene.Node node) {
        Label l = new Label(text);
        l.getStyleClass().add("form-label");
        return new VBox(4, l, node);
    }
}
