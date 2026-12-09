package cl.duoc.escenaviva.view.components;

import javafx.scene.shape.SVGPath;

/**
 * Íconos dibujados con SVGPath (sin librerías externas).
 * Cada constante es el trazo ("d") de un ícono SVG de 24x24.
 */
public final class Iconos {

    public static final String MASCARAS = "M3 3h9v6a4.5 4.5 0 0 1-9 0V3zm2 2v4a2.5 2.5 0 0 0 5 0V5H5zm8 4h8v6a4.5 4.5 0 0 1-9 0v-3.2A6.5 6.5 0 0 0 13 9z";
    public static final String LISTA = "M9 3h6a1 1 0 0 1 1 1v1h2a2 2 0 0 1 2 2v13a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2h2V4a1 1 0 0 1 1-1zm1 2v2h4V5h-4zM8 11v2h2v-2H8zm4 0v2h4v-2h-4zm-4 4v2h2v-2H8zm4 0v2h4v-2h-4z";
    public static final String DINERO = "M12 2a10 10 0 1 1 0 20 10 10 0 0 1 0-20zm0 2a8 8 0 1 0 0 16 8 8 0 0 0 0-16zm1 2v1.1c1.4.3 2.5 1.2 2.6 2.6h-2c-.1-.5-.6-.9-1.6-.9-1 0-1.6.4-1.6 1s.5.9 1.9 1.2c2 .5 3.4 1.2 3.4 3.1 0 1.4-1.1 2.4-2.7 2.7V18h-2v-1.2c-1.6-.3-2.8-1.3-2.9-2.9h2c.1.7.8 1.1 1.9 1.1 1.1 0 1.7-.4 1.7-1 0-.6-.5-.9-2-1.3-1.9-.4-3.3-1.1-3.3-3 0-1.3 1-2.3 2.6-2.6V6h2z";
    public static final String PERSONAS = "M8 11a3 3 0 1 1 0-6 3 3 0 0 1 0 6zm8 0a3 3 0 1 1 0-6 3 3 0 0 1 0 6zM2 19c0-3 2.7-5 6-5s6 2 6 5H2zm12.6 0c0-1.7-.6-3.2-1.7-4.3.9-.4 2-.7 3.1-.7 3.3 0 6 2 6 5h-7.4z";
    public static final String MAS = "M11 5h2v6h6v2h-6v6h-2v-6H5v-2h6z";
    public static final String LAPIZ = "M3 17.2V21h3.8L17.8 9.9l-3.8-3.8L3 17.2zM20.7 7a1 1 0 0 0 0-1.4l-2.3-2.3a1 1 0 0 0-1.4 0l-1.8 1.8 3.8 3.8L20.7 7z";
    public static final String BASURERO = "M9 3h6l1 2h4v2H4V5h4l1-2zM6 9h12l-1 11a2 2 0 0 1-2 2H9a2 2 0 0 1-2-2L6 9zm4 2v8h1.5v-8H10zm3 0v8h1.5v-8H13z";
    public static final String FLECHA_IZQ = "M20 11H7.8l5.6-5.6L12 4l-8 8 8 8 1.4-1.4L7.8 13H20z";
    public static final String FLECHA_DER = "M4 11h12.2l-5.6-5.6L12 4l8 8-8 8-1.4-1.4 5.6-5.6H4z";
    public static final String CANDADO = "M12 2a5 5 0 0 1 5 5v3h1a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2v-8a2 2 0 0 1 2-2h1V7a5 5 0 0 1 5-5zm0 2a3 3 0 0 0-3 3v3h6V7a3 3 0 0 0-3-3z";
    public static final String CALENDARIO = "M7 2h2v2h6V2h2v2h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2V2zM5 9v11h14V9H5z";
    public static final String LUPA = "M10 2a8 8 0 0 1 6.3 12.9l5.4 5.4-1.4 1.4-5.4-5.4A8 8 0 1 1 10 2zm0 2a6 6 0 1 0 0 12 6 6 0 0 0 0-12z";

    private Iconos() {
    }

    /** Crea un ícono listo para usar. La clase CSS "icono" le da el color. */
    public static SVGPath crear(String trazo, double escala) {
        SVGPath icono = new SVGPath();
        icono.setContent(trazo);
        icono.setScaleX(escala);
        icono.setScaleY(escala);
        icono.getStyleClass().add("icono");
        return icono;
    }
}
