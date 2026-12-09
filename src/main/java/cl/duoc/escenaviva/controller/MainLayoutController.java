package cl.duoc.escenaviva.controller;

import cl.duoc.escenaviva.view.components.Iconos;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

/**
 * Controlador del "marco" de la aplicación: menú lateral + área central.
 * No tiene lógica de encargos; solo navega.
 */
public class MainLayoutController {

    @FXML private StackPane areaContenido;
    @FXML private Button navEncargos;
    @FXML private Button navCrear;

    @FXML
    private void initialize() {
        navEncargos.setGraphic(Iconos.crear(Iconos.LISTA, 0.75));
        navCrear.setGraphic(Iconos.crear(Iconos.MAS, 0.75));

        Navegador.configurar(areaContenido, this::marcarOpcion);
        Navegador.irAEncargos();
    }

    @FXML
    private void onEncargos() {
        Navegador.irAEncargos();
    }

    @FXML
    private void onCrearEncargo() {
        Navegador.irAFormulario(null);
    }

    /** Marca como activa la opción del menú que corresponde a la vista mostrada. */
    private void marcarOpcion(String vista) {
        navEncargos.getStyleClass().remove("activo");
        navCrear.getStyleClass().remove("activo");

        if (Navegador.ENCARGOS.equals(vista)) {
            navEncargos.getStyleClass().add("activo");
        } else {
            navCrear.getStyleClass().add("activo");
        }
    }
}
