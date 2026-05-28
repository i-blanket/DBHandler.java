module com.example.shoesapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;


    opens com.example.shoesapp to javafx.fxml;
    exports com.example.shoesapp;
    exports com.example.shoesapp.Controller;
    exports com.example.shoesapp.Model;
    opens com.example.shoesapp.Controller to javafx.graphics, javafx.fxml;

}