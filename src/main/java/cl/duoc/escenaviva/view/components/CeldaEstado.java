package cl.duoc.escenaviva.view.components;

import cl.duoc.escenaviva.model.Estado;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;

/**
 * Celda de la tabla que muestra el estado como una "píldora" de color.
 * Hereda de TableCell y sobrescribe updateItem(), que JavaFX llama cada vez
 * que la celda tiene que dibujar un valor.
 *
 * La clase CSS sale del nombre del enum:
 * badge-registrado, badge-en_proceso, badge-listo, badge-cerrado.
 */
public class CeldaEstado<T> extends TableCell<T, Estado> {

    private final Label badge = new Label();

    public CeldaEstado() {
        setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
    }

    @Override
    protected void updateItem(Estado estado, boolean vacio) {
        super.updateItem(estado, vacio);

        if (vacio || estado == null) {
            setGraphic(null);
            return;
        }

        badge.setText(estado.toString());   // "En proceso", gracias al toString() del enum
        badge.getStyleClass().setAll("badge", "badge-" + estado.name().toLowerCase());
        setGraphic(badge);
    }
}
