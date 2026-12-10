module cl.duoc.escenaviva {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    exports cl.duoc.escenaviva;
    opens cl.duoc.escenaviva.controller to javafx.fxml;
    opens cl.duoc.escenaviva.view.components to javafx.fxml;
    opens cl.duoc.escenaviva.model to javafx.base;
}