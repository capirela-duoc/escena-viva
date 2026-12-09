package cl.duoc.escenaviva.controller;

import cl.duoc.escenaviva.model.EncargoEscenografia;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.util.function.Consumer;

/**
 * Cambia la vista que se muestra en el área central del MainLayout.
 * Cualquier controlador puede pedir "ir a encargos" o "ir al formulario"
 * sin conocer al MainLayout.
 */
public final class Navegador {

    public static final String ENCARGOS = "Principal.fxml";
    public static final String FORMULARIO = "Formulario.fxml";
    private static final String RUTA = "/cl/duoc/escenaviva/view/";

    private static StackPane contenedor;
    private static Consumer<String> alCambiarVista;   // avisa al menú qué opción marcar

    private Navegador() {
    }

    /** Lo llama MainLayoutController al iniciar la aplicación. */
    static void configurar(StackPane area, Consumer<String> avisoMenu) {
        contenedor = area;
        alCambiarVista = avisoMenu;
    }

    public static void irAEncargos() {
        mostrar(ENCARGOS);
    }

    /**
     * encargo == null: formulario vacío para registrar uno nuevo (RF1).
     * encargo != null: formulario con los datos cargados para editarlo (RF4).
     */
    public static void irAFormulario(EncargoEscenografia encargo) {
        FormularioController controlador = mostrar(FORMULARIO);

        if (controlador != null && encargo != null) {
            controlador.cargarEncargo(encargo);
        }
    }

    /** Carga el FXML, lo pone en el centro y devuelve su controlador. */
    private static <C> C mostrar(String vista) {
        try {
            FXMLLoader cargador = new FXMLLoader(Navegador.class.getResource(RUTA + vista));
            Parent raiz = cargador.load();
            contenedor.getChildren().setAll(raiz);

            if (alCambiarVista != null) {
                alCambiarVista.accept(vista);
            }
            return cargador.getController();

        } catch (IOException e) {
            throw new IllegalStateException("No se pudo cargar la vista " + vista, e);
        }
    }
}
