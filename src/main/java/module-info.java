module com.example.projectwomenshop {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;

    opens com.example.projectwomenshop to javafx.fxml;
    exports com.example.projectwomenshop;
}