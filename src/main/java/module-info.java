module com.example.projectwomenshop {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.projectwomenshop to javafx.fxml;

    exports com.example.projectwomenshop;
    exports com.example.projectwomenshop.controller;

    opens com.example.projectwomenshop.controller to javafx.fxml;

    exports com.example.projectwomenshop.model;

    opens com.example.projectwomenshop.model to javafx.base;
}