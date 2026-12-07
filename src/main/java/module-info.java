module cl.duoc.escenaviva.escenaviva {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duoc.escenaviva to javafx.fxml;
    exports cl.duoc.escenaviva;
}