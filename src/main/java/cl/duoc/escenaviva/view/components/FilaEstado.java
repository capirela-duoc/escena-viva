package cl.duoc.escenaviva.view.components;

import cl.duoc.escenaviva.model.EncargoEscenografia;
import javafx.scene.control.TableRow;

/**
 * Fila de la tabla que cambia de estilo según el estado del encargo (I2).
 * Hereda de TableRow y sobrescribe updateItem(), igual que CeldaEstado.
 *
 * La clase CSS sale del nombre del enum:
 * fila-registrado, fila-en_proceso, fila-listo, fila-cerrado.
 *
 * Uso en el controlador:
 *   tblEncargos.setRowFactory(tabla -> new FilaEstado());
 */
public class FilaEstado extends TableRow<EncargoEscenografia> {

    private static final String[] CLASES = {
            "fila-registrado", "fila-en_proceso", "fila-listo", "fila-cerrado"
    };

    @Override
    protected void updateItem(EncargoEscenografia encargo, boolean vacio) {
        super.updateItem(encargo, vacio);

        // Las filas se reutilizan al hacer scroll: primero se limpia el estilo anterior
        getStyleClass().removeAll(CLASES);

        if (!vacio && encargo != null) {
            getStyleClass().add("fila-" + encargo.getEstado().name().toLowerCase());
        }
    }
}