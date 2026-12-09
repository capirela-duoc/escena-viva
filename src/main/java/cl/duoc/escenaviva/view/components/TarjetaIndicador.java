package cl.duoc.escenaviva.view.components;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;

/**
 * Componente reutilizable: tarjeta con ícono, título, valor y subtítulo.
 * Hereda de HBox, así que se usa directo en el FXML:
 *   <TarjetaIndicador fx:id="indTotal" titulo="Total Encargos" subtitulo="Registrados" icono="LISTA"/>
 * y desde el controlador se cambia el valor: indTotal.setValor("12");
 */
public class TarjetaIndicador extends HBox {

    private final Label lblTitulo = new Label();
    private final Label lblValor = new Label("0");
    private final Label lblSubtitulo = new Label();
    private final SVGPath icono = Iconos.crear(Iconos.LISTA, 1.1);
    private String nombreIcono = "LISTA";

    public TarjetaIndicador() {
        getStyleClass().add("tarjeta-indicador");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(16);

        Circle fondo = new Circle(26);
        fondo.getStyleClass().add("indicador-circulo");
        StackPane circulo = new StackPane(fondo, icono);

        lblTitulo.getStyleClass().add("indicador-titulo");
        lblValor.getStyleClass().add("indicador-valor");
        lblSubtitulo.getStyleClass().add("indicador-subtitulo");
        VBox textos = new VBox(2, lblTitulo, lblValor, lblSubtitulo);

        getChildren().addAll(circulo, textos);
    }

    // FXMLLoader usa estos getters y setters para los atributos titulo, valor, subtitulo e icono.

    public String getTitulo() {
        return lblTitulo.getText();
    }

    public void setTitulo(String titulo) {
        lblTitulo.setText(titulo);
    }

    public String getValor() {
        return lblValor.getText();
    }

    public void setValor(String valor) {
        lblValor.setText(valor);
    }

    public String getSubtitulo() {
        return lblSubtitulo.getText();
    }

    public void setSubtitulo(String subtitulo) {
        lblSubtitulo.setText(subtitulo);
    }

    public String getIcono() {
        return nombreIcono;
    }

    /** Recibe el nombre del ícono: LISTA, DINERO o PERSONAS. */
    public void setIcono(String nombre) {
        this.nombreIcono = nombre;

        if ("DINERO".equals(nombre)) {
            icono.setContent(Iconos.DINERO);
        } else if ("PERSONAS".equals(nombre)) {
            icono.setContent(Iconos.PERSONAS);
        } else {
            icono.setContent(Iconos.LISTA);
        }
    }
}
