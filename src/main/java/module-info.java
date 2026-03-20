module com.payroll {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens com.payroll to javafx.fxml;
    opens com.payroll.view to javafx.fxml;
    opens com.payroll.model to javafx.base;
    opens com.payroll.controller to javafx.fxml;

    exports com.payroll;
    exports com.payroll.view;
    exports com.payroll.model;
    exports com.payroll.controller;
    exports com.payroll.database;
}
