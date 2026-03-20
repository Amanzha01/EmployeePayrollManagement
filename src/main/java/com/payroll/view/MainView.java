package com.payroll.view;

import com.payroll.controller.AuthController;
import com.payroll.model.User;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class MainView {
    private final Stage stage;
    private final User currentUser;
    private BorderPane mainLayout;
    private Button activeNavBtn;

    public MainView(Stage stage, User user) {
        this.stage = stage;
        this.currentUser = user;
    }

    public Scene buildScene() {
        mainLayout = new BorderPane();
        mainLayout.setLeft(buildSidebar());
        showDashboard();

        Scene scene = new Scene(mainLayout, 1200, 750);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        return scene;
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(0);
        sidebar.getStyleClass().add("sidebar");

        // App title
        Label appTitle = new Label("💼 PayrollPro");
        appTitle.getStyleClass().add("sidebar-title");
        Label appSub = new Label("Management System");
        appSub.getStyleClass().add("sidebar-subtitle");

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: rgba(255,255,255,0.1);");

        // Nav buttons
        Button dashBtn    = createNavBtn("🏠  Dashboard",    () -> showDashboard());
        Button empBtn     = createNavBtn("👥  Employees",    () -> showEmployees());
        Button attBtn     = createNavBtn("📅  Attendance",   () -> showAttendance());
        Button payBtn     = createNavBtn("💰  Payroll",      () -> showPayroll());
        Button reportBtn  = createNavBtn("📊  Reports",      () -> showReports());

        setActiveNav(dashBtn);

        VBox navButtons = new VBox(0, dashBtn, empBtn, attBtn, payBtn, reportBtn);

        if (currentUser.isAdmin()) {
            Button usersBtn = createNavBtn("🔒  Manage Users", () -> showUsers());
            navButtons.getChildren().add(usersBtn);
        }

        // Spacer
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // User info at bottom
        Label userLabel = new Label("👤 " + currentUser.getUsername());
        userLabel.setStyle("-fx-text-fill: #c5cae9; -fx-font-size: 13px; -fx-padding: 0 15 5 15;");
        Label roleLabel = new Label(currentUser.getRole());
        roleLabel.setStyle("-fx-background-color: rgba(255,255,255,0.15); -fx-text-fill: white; " +
            "-fx-background-radius: 10; -fx-padding: 2 10 2 10; -fx-font-size: 11px; -fx-font-weight: bold;");
        HBox roleBox = new HBox(roleLabel);
        roleBox.setPadding(new Insets(0, 15, 8, 15));

        Button logoutBtn = new Button("⬅  Logout");
        logoutBtn.getStyleClass().add("logout-button");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> {
            AuthController.logout();
            LoginView loginView = new LoginView(stage);
            stage.setScene(loginView.buildScene());
            stage.setTitle("PayrollPro - Login");
        });

        Separator sep2 = new Separator();
        sep2.setStyle("-fx-background-color: rgba(255,255,255,0.1);");

        sidebar.getChildren().addAll(appTitle, appSub, sep,
            navButtons, spacer, sep2, userLabel, roleBox, logoutBtn);
        return sidebar;
    }

    private Button createNavBtn(String text, Runnable action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("nav-button");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnAction(e -> {
            setActiveNav(btn);
            action.run();
        });
        return btn;
    }

    private void setActiveNav(Button btn) {
        if (activeNavBtn != null) {
            activeNavBtn.getStyleClass().remove("nav-button-active");
            if (!activeNavBtn.getStyleClass().contains("nav-button"))
                activeNavBtn.getStyleClass().add("nav-button");
        }
        activeNavBtn = btn;
        btn.getStyleClass().remove("nav-button");
        btn.getStyleClass().add("nav-button-active");
    }

    private void showDashboard() {
        DashboardView view = new DashboardView(currentUser);
        mainLayout.setCenter(view.build());
    }

    private void showEmployees() {
        EmployeeView view = new EmployeeView(currentUser);
        mainLayout.setCenter(view.build());
    }

    private void showAttendance() {
        AttendanceView view = new AttendanceView(currentUser);
        mainLayout.setCenter(view.build());
    }

    private void showPayroll() {
        PayrollView view = new PayrollView(currentUser);
        mainLayout.setCenter(view.build());
    }

    private void showReports() {
        ReportView view = new ReportView(currentUser);
        mainLayout.setCenter(view.build());
    }

    private void showUsers() {
        UserManagementView view = new UserManagementView(currentUser);
        mainLayout.setCenter(view.build());
    }
}
