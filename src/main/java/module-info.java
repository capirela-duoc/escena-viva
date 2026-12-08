module cl.duoc.escenaviva.escenaviva {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;
    requires java.sql;

    exports cl.duoc.escenaviva;
    opens cl.duoc.escenaviva to javafx.fxml;
}