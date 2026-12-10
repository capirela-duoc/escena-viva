package cl.duoc.escenaviva.view.components;

import javafx.scene.control.Alert;

import java.net.URL;

/**
 * Crea los diálogos (Alert) de la aplicación con la hoja de estilos propia (RF7).
 * Sin esto, los Alert se abren con el estilo por defecto de JavaFX.
 */
public final class Alertas {

    private static final String ESTILOS = "/cl/duoc/escenaviva/view/styles/styles.css";

    private Alertas() {
    }

    public static Alert crear(Alert.AlertType tipo, String encabezado, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje);
        alerta.setHeaderText(encabezado);

        URL hoja = Alertas.class.getResource(ESTILOS);
        if (hoja != null) {
            alerta.getDialogPane().getStylesheets().add(hoja.toExternalForm());
        }
        return alerta;
    }
}