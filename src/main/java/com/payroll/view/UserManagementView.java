package com.payroll.view;

import com.payroll.controller.AuthController;
import com.payroll.model.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;
import java.util.List;

public class UserManagementView {
    private final User currentUser;
    private final AuthController controller = new AuthController();
    private TableView<User> table;
    private ObservableList<User> data;

    public UserManagementView(User user) { this.currentUser = user; }

    public VBox build() {
        VBox root = new VBox(0);
        root.setStyle("-fx-background-color: #f0f2f5;");

        HBox header = new HBox(15);
        header.getStyleClass().add("page-header");
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(3);
        Label title = new Label("🔒 User Management");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Manage system users and access roles");
        sub.getStyleClass().add("page-subtitle");
        titleBox.getChildren().addAll(title, sub);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button addBtn = new Button("+ Add User");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> openAddDialog());
        header.getChildren().addAll(titleBox, spacer, addBtn);

        VBox content = new VBox(16);
        content.setPadding(new Insets(20));

        VBox tableCard = new VBox(12);
        tableCard.getStyleClass().add("content-card");

        table = buildTable();
        loadData();
        tableCard.getChildren().add(table);
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        content.getChildren().add(tableCard);
        VBox.setVgrow(content, Priority.ALWAYS);
        root.getChildren().addAll(header, content);
        return root;
    }

    private TableView<User> buildTable() {
        TableView<User> t = new TableView<>();
        t.getStyleClass().add("table-view");
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<User, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getUserId())));
        idCol.setPrefWidth(60);

        TableColumn<User, String> nameCol = new TableColumn<>("Username");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));

        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole()));
        roleCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                Label badge = new Label(item);
                badge.getStyleClass().add("ADMIN".equals(item) ? "badge-admin" : "badge-hr");
                setGraphic(badge);
            }
        });

        TableColumn<User, Void> actCol = new TableColumn<>("Actions");
        actCol.setPrefWidth(100);
        actCol.setCellFactory(c -> new TableCell<>() {
            final Button delBtn = new Button("Delete");
            { delBtn.getStyleClass().add("btn-danger");
              delBtn.setStyle("-fx-font-size: 11px; -fx-padding: 4 10 4 10;"); }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                User u = getTableView().getItems().get(getIndex());
                delBtn.setDisable(u.getUserId() == currentUser.getUserId());
                delBtn.setOnAction(e -> {
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                        "Delete user '" + u.getUsername() + "'?", ButtonType.OK, ButtonType.CANCEL);
                    alert.showAndWait().ifPresent(btn -> {
                        if (btn == ButtonType.OK) { controller.deleteUser(u.getUserId()); loadData(); }
                    });
                });
                HBox box = new HBox(delBtn);
                box.setAlignment(Pos.CENTER);
                setGraphic(box);
            }
        });

        t.getColumns().addAll(idCol, nameCol, roleCol, actCol);
        return t;
    }

    private void loadData() {
        data = FXCollections.observableArrayList(controller.getAllUsers());
        table.setItems(data);
    }

    private void openAddDialog() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Add User");
        dialog.setResizable(false);

        VBox form = new VBox(14);
        form.setPadding(new Insets(25));
        form.setPrefWidth(340);

        Label dlgTitle = new Label("Add New User");
        dlgTitle.getStyleClass().add("section-title");

        TextField usernameF = new TextField();
        usernameF.setPromptText("Username");
        usernameF.getStyleClass().add("text-field");

        PasswordField passF = new PasswordField();
        passF.setPromptText("Password");
        passF.getStyleClass().add("password-field");

        ComboBox<String> roleCombo = new ComboBox<>(FXCollections.observableArrayList("ADMIN", "HR"));
        roleCombo.setValue("HR");
        roleCombo.getStyleClass().add("combo-box");
        roleCombo.setMaxWidth(Double.MAX_VALUE);

        Label errLbl = new Label();
        errLbl.getStyleClass().add("error-label");

        Button saveBtn = new Button("Add User");
        saveBtn.getStyleClass().add("btn-primary");
        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("btn-secondary");
        cancelBtn.setOnAction(e -> dialog.close());

        saveBtn.setOnAction(e -> {
            String uname = usernameF.getText().trim();
            String pass = passF.getText().trim();
            if (uname.isEmpty() || pass.isEmpty()) { errLbl.setText("All fields required."); return; }
            if (pass.length() < 4) { errLbl.setText("Password must be at least 4 characters."); return; }
            boolean ok = controller.addUser(uname, pass, roleCombo.getValue());
            if (ok) { loadData(); dialog.close(); }
            else errLbl.setText("Username already exists.");
        });

        HBox btns = new HBox(10, saveBtn, cancelBtn);
        btns.setAlignment(Pos.CENTER_RIGHT);

        form.getChildren().addAll(dlgTitle,
            lbl("Username", usernameF), lbl("Password", passF),
            lbl("Role", roleCombo), errLbl, btns);

        Scene scene = new Scene(form);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private VBox lbl(String text, javafx.scene.Node node) {
        Label l = new Label(text); l.getStyleClass().add("form-label");
        return new VBox(4, l, node);
    }
}
