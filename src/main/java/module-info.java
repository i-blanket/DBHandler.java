module com.example.shoesapp {
    requires javafx.base;
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.desktop;
    requires java.sql;

    exports com.example.shoesapp;
    exports com.example.shoesapp.Controller;
    exports com.example.shoesapp.Model;

    opens com.example.shoesapp to javafx.fxml;
    opens com.example.shoesapp.Controller to javafx.fxml, javafx.graphics;
}
