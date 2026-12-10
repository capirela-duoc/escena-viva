package cl.duoc.escenaviva;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        URL rutaFxml = App.class.getResource(
                "/cl/duoc/escenaviva/view/MainLayout.fxml");

        if (rutaFxml == null) {
            throw new IllegalStateException(
                    "No se encontró el archivo MainLayout.fxml.");
        }

        FXMLLoader cargador = new FXMLLoader(rutaFxml);

        Parent raiz = cargador.load();

        Scene escena = new Scene(raiz, 1280, 760);

        stage.setTitle("Gestión de Escenografía - Escena Viva");
        stage.setMinWidth(1100);
        stage.setMinHeight(650);

        stage.setScene(escena);

        stage.show();
    }

    public static void main(String[] args)
    {
        launch(args);
    }
}
