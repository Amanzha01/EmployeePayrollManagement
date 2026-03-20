package com.payroll.view;

import com.payroll.controller.EmployeeController;
import com.payroll.model.Employee;
import com.payroll.model.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;

import java.util.List;

public class EmployeeView {
    private final User currentUser;
    private final EmployeeController controller = new EmployeeController();
    private TableView<Employee> table;
    private ObservableList<Employee> data;
    private TextField searchField;

    public EmployeeView(User user) { this.currentUser = user; }

    public VBox build() {
        VBox root = new VBox(0);
        root.setStyle("-fx-background-color: #f0f2f5;");

        // Header bar
        HBox header = new HBox(15);
        header.getStyleClass().add("page-header");
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(3);
        Label title = new Label("👥 Employee Management");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Add, edit and manage employee records");
        sub.getStyleClass().add("page-subtitle");
        titleBox.getChildren().addAll(title, sub);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addBtn = new Button("+ Add Employee");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> openEmployeeDialog(null));

        header.getChildren().addAll(titleBox, spacer, addBtn);

        // Content
        VBox content = new VBox(16);
        content.setPadding(new Insets(20));

        // Search bar
        HBox searchRow = new HBox(12);
        searchRow.setAlignment(Pos.CENTER_LEFT);
        searchField = new TextField();
        searchField.getStyleClass().add("search-field");
        searchField.setPromptText("🔍  Search employees...");
        searchField.textProperty().addListener((obs, old, val) -> filterTable(val));
        searchRow.getChildren().add(searchField);

        // Table
        VBox tableCard = new VBox(12);
        tableCard.getStyleClass().add("content-card");

        table = buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);
        loadData();

        tableCard.getChildren().add(table);
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        content.getChildren().addAll(searchRow, tableCard);
        VBox.setVgrow(content, Priority.ALWAYS);
        root.getChildren().addAll(header, content);
        VBox.setVgrow(root, Priority.ALWAYS);
        return root;
    }

    private TableView<Employee> buildTable() {
        TableView<Employee> t = new TableView<>();
        t.getStyleClass().add("table-view");
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Employee, String> idCol = col("ID", e -> String.valueOf(e.getEmployeeId()), 50);
        TableColumn<Employee, String> nameCol = col("Name", Employee::getName, 160);
        TableColumn<Employee, String> deptCol = col("Department", Employee::getDepartment, 120);
        TableColumn<Employee, String> desigCol = col("Designation", Employee::getDesignation, 150);
        TableColumn<Employee, String> salCol = col("Basic Salary", e -> String.format("Rs. %,.2f", e.getBasicSalary()), 130);
        TableColumn<Employee, String> emailCol = col("Email", Employee::getEmail, 180);
        TableColumn<Employee, String> phoneCol = col("Phone", Employee::getPhone, 110);

        TableColumn<Employee, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setPrefWidth(150);
        actionsCol.setCellFactory(c -> new TableCell<>() {
            final Button editBtn = new Button("Edit");
            final Button delBtn = new Button("Delete");
            { editBtn.getStyleClass().add("btn-warning");
              delBtn.getStyleClass().add("btn-danger");
              editBtn.setStyle(editBtn.getStyle() + "-fx-font-size: 11px; -fx-padding: 4 10 4 10;");
              delBtn.setStyle(delBtn.getStyle() + "-fx-font-size: 11px; -fx-padding: 4 10 4 10;"); }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                Employee emp = getTableView().getItems().get(getIndex());
                editBtn.setOnAction(e -> openEmployeeDialog(emp));
                delBtn.setOnAction(e -> confirmDelete(emp));
                if (!currentUser.isAdmin()) delBtn.setDisable(true);
                HBox box = new HBox(6, editBtn, delBtn);
                box.setAlignment(Pos.CENTER);
                setGraphic(box);
            }
        });

        t.getColumns().addAll(idCol, nameCol, deptCol, desigCol, salCol, emailCol, phoneCol, actionsCol);
        return t;
    }

    private <T> TableColumn<Employee, String> col(String name, java.util.function.Function<Employee,String> getter, double w) {
        TableColumn<Employee, String> col = new TableColumn<>(name);
        col.setCellValueFactory(c -> new SimpleStringProperty(getter.apply(c.getValue())));
        col.setPrefWidth(w);
        return col;
    }

    private void loadData() {
        data = FXCollections.observableArrayList(controller.getAllEmployees());
        table.setItems(data);
    }

    private void filterTable(String query) {
        if (query == null || query.isEmpty()) {
            table.setItems(data);
            return;
        }
        String q = query.toLowerCase();
        ObservableList<Employee> filtered = FXCollections.observableArrayList();
        for (Employee e : data) {
            if (e.getName().toLowerCase().contains(q) ||
                e.getDepartment().toLowerCase().contains(q) ||
                e.getDesignation().toLowerCase().contains(q)) {
                filtered.add(e);
            }
        }
        table.setItems(filtered);
    }

    private void openEmployeeDialog(Employee existing) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(existing == null ? "Add Employee" : "Edit Employee");
        dialog.setResizable(false);

        VBox form = new VBox(14);
        form.setPadding(new Insets(25));
        form.setPrefWidth(420);

        Label dlgTitle = new Label(existing == null ? "Add New Employee" : "Edit Employee");
        dlgTitle.getStyleClass().add("section-title");

        TextField nameF = field(existing != null ? existing.getName() : "", "Full Name");
        TextField deptF = field(existing != null ? existing.getDepartment() : "", "Department");
        TextField desigF = field(existing != null ? existing.getDesignation() : "", "Designation");
        TextField salF = field(existing != null ? String.valueOf(existing.getBasicSalary()) : "", "Basic Salary");
        TextField emailF = field(existing != null ? existing.getEmail() : "", "Email");
        TextField phoneF = field(existing != null ? existing.getPhone() : "", "Phone");
        TextField dateF = field(existing != null ? existing.getJoinDate() : "", "Join Date (YYYY-MM-DD)");

        Label errLbl = new Label();
        errLbl.getStyleClass().add("error-label");

        Button saveBtn = new Button(existing == null ? "Add Employee" : "Save Changes");
        saveBtn.getStyleClass().add("btn-primary");
        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("btn-secondary");
        cancelBtn.setOnAction(e -> dialog.close());

        saveBtn.setOnAction(e -> {
            try {
                Employee emp = existing != null ? existing : new Employee();
                emp.setName(nameF.getText().trim());
                emp.setDepartment(deptF.getText().trim());
                emp.setDesignation(desigF.getText().trim());
                emp.setBasicSalary(Double.parseDouble(salF.getText().trim()));
                emp.setEmail(emailF.getText().trim());
                emp.setPhone(phoneF.getText().trim());
                emp.setJoinDate(dateF.getText().trim());

                if (emp.getName().isEmpty() || emp.getDepartment().isEmpty()) {
                    errLbl.setText("Name and Department are required.");
                    return;
                }

                boolean ok = existing == null ? controller.addEmployee(emp) : controller.updateEmployee(emp);
                if (ok) { loadData(); dialog.close(); }
                else errLbl.setText("Failed to save. Please try again.");
            } catch (NumberFormatException ex) {
                errLbl.setText("Invalid salary value.");
            }
        });

        HBox btns = new HBox(10, saveBtn, cancelBtn);
        btns.setAlignment(Pos.CENTER_RIGHT);
        btns.setPadding(new Insets(5, 0, 0, 0));

        form.getChildren().addAll(dlgTitle,
            labeled("Full Name", nameF), labeled("Department", deptF),
            labeled("Designation", desigF), labeled("Basic Salary (Rs.)", salF),
            labeled("Email", emailF), labeled("Phone", phoneF),
            labeled("Join Date", dateF), errLbl, btns);

        Scene scene = new Scene(form);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private void confirmDelete(Employee emp) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText("Delete Employee");
        alert.setContentText("Are you sure you want to delete " + emp.getName() + "?");
        alert.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                controller.deleteEmployee(emp.getEmployeeId());
                loadData();
            }
        });
    }

    private TextField field(String val, String prompt) {
        TextField tf = new TextField(val);
        tf.setPromptText(prompt);
        tf.getStyleClass().add("text-field");
        return tf;
    }

    private VBox labeled(String label, javafx.scene.Node node) {
        Label lbl = new Label(label);
        lbl.getStyleClass().add("form-label");
        VBox box = new VBox(4, lbl, node);
        return box;
    }
}
