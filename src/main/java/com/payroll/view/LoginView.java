package com.payroll.view;

import com.payroll.controller.AuthController;
import com.payroll.model.User;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class LoginView {
    private final Stage stage;
    private final AuthController authController;
    private TextField usernameField;
    private PasswordField passwordField;
    private Label errorLabel;

    public LoginView(Stage stage) {
        this.stage = stage;
        this.authController = new AuthController();
    }

    public Scene buildScene() {
        StackPane root = new StackPane();
        root.getStyleClass().add("login-root");

        VBox card = new VBox(18);
        card.getStyleClass().add("login-card");
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(400);
        card.setMaxHeight(Double.MAX_VALUE);

        // Logo / Title
        Text title = new Text("💼 PayrollPro");
        title.getStyleClass().add("login-title");

        Text subtitle = new Text("Employee Payroll Management System");
        subtitle.getStyleClass().add("login-subtitle");

        VBox titleBox = new VBox(6, title, subtitle);
        titleBox.setAlignment(Pos.CENTER);

        Separator sep = new Separator();
        sep.setPadding(new Insets(5, 0, 5, 0));

        // Username
        Label usernameLabel = new Label("Username");
        usernameLabel.getStyleClass().add("form-label");
        usernameField = new TextField();
        usernameField.setPromptText("Enter username");
        usernameField.getStyleClass().add("text-field");

        // Password
        Label passLabel = new Label("Password");
        passLabel.getStyleClass().add("form-label");
        passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");
        passwordField.getStyleClass().add("password-field");

        // Error label
        errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");
        errorLabel.setVisible(false);

        // Login button
        Button loginBtn = new Button("Login");
        loginBtn.getStyleClass().add("btn-primary");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setPrefHeight(44);
        loginBtn.setOnAction(e -> handleLogin());

        // Allow Enter key
        passwordField.setOnAction(e -> handleLogin());
        usernameField.setOnAction(e -> passwordField.requestFocus());

        // Hint label
        Label hint = new Label("Demo: admin/admin123 or hr/hr123");
        hint.getStyleClass().add("info-text");
        hint.setAlignment(Pos.CENTER);

        VBox userBox = new VBox(5, usernameLabel, usernameField);
        VBox passBox = new VBox(5, passLabel, passwordField);

        card.getChildren().addAll(titleBox, sep, userBox, passBox, errorLabel, loginBtn, hint);

        StackPane.setAlignment(card, Pos.CENTER);
        root.getChildren().add(card);

        Scene scene = new Scene(root, 1100, 700);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        return scene;
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter username and password.");
            return;
        }

        User user = authController.login(username, password);
        if (user != null) {
            MainView mainView = new MainView(stage, user);
            stage.setScene(mainView.buildScene());
            stage.setTitle("PayrollPro - " + user.getUsername() + " (" + user.getRole() + ")");
        } else {
            showError("Invalid username or password.");
            passwordField.clear();
        }
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }
}
