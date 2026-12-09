package cl.duoc.escenaviva.view.components;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.TableCell;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;

import java.util.function.Consumer;

/**
 * Celda con los botones Editar (lápiz) y Eliminar (basurero) de cada fila.
 * No sabe qué hacer al hacer clic: el controlador le entrega esas acciones
 * en el constructor (alEditar y alEliminar).
 *
 * Uso en el controlador:
 *   colAcciones.setCellFactory(columna -> new CeldaAcciones<>(this::editar, this::eliminar));
 */
public class CeldaAcciones<T> extends TableCell<T, Void> {

    private final HBox caja;

    public CeldaAcciones(Consumer<T> alEditar, Consumer<T> alEliminar) {
        Button btnEditar = crearBoton(Iconos.LAPIZ, "Editar", "btn-accion");
        Button btnEliminar = crearBoton(Iconos.BASURERO, "Eliminar", "btn-accion-peligro");

        // getTableRow().getItem() es el encargo de la fila donde se hizo clic
        btnEditar.setOnAction(evento -> alEditar.accept(getTableRow().getItem()));
        btnEliminar.setOnAction(evento -> alEliminar.accept(getTableRow().getItem()));

        caja = new HBox(4, btnEditar, btnEliminar);
        caja.setAlignment(Pos.CENTER);
        setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
    }

    private Button crearBoton(String icono, String texto, String estilo) {
        Button boton = new Button();
        boton.setGraphic(Iconos.crear(icono, 0.75));
        boton.setTooltip(new Tooltip(texto));
        boton.setAccessibleText(texto);
        boton.getStyleClass().setAll(estilo);
        return boton;
    }

    @Override
    protected void updateItem(Void item, boolean vacio) {
        super.updateItem(item, vacio);

        boolean sinFila = vacio || getTableRow() == null || getTableRow().getItem() == null;
        setGraphic(sinFila ? null : caja);
    }
}
