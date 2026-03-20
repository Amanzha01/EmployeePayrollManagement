package com.payroll;

import com.payroll.database.DatabaseManager;
import com.payroll.view.LoginView;
import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Initialize database
        DatabaseManager.getInstance();

        // Build login screen
        LoginView loginView = new LoginView(primaryStage);
        primaryStage.setScene(loginView.buildScene());
        primaryStage.setTitle("PayrollPro - Login");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.setWidth(1200);
        primaryStage.setHeight(750);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    @Override
    public void stop() {
        // Close DB connection on exit
        try {
            var conn = DatabaseManager.getInstance().getConnection();
            if (conn != null && !conn.isClosed()) conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
