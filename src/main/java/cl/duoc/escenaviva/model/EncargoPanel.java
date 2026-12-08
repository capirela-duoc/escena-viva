package cl.duoc.escenaviva.model;
import java.time.LocalDate;

public class EncargoPanel extends EncargoEscenografia {
    private float ancho;
    private float alto;
    private String material;

    // CONSTRUCTOR PARA UN ENCARGO NUEVO (FORMULARIO)
    public EncargoPanel(String codigo, String descripcion, CompaniaTeatral compania,
                        float ancho, float alto, String material) {
        super(codigo, descripcion, compania);

        setAncho(ancho);
        setAlto(alto);
        setMaterial(material);
    }

    // CONSTRUCTOR PARA RECONSTRUIR UN ENCARGO LEÍDO DESDE LA BD
    public EncargoPanel(String codigo, String descripcion,
                        LocalDate fechaRegistro, Estado estado,
                        CompaniaTeatral compania,
                        float ancho, float alto, String material) {
        super(codigo, descripcion, fechaRegistro, estado, compania);

        setAncho(ancho);
        setAlto(alto);
        setMaterial(material);
    }

    public float getAncho() {
        return ancho;
    }

    // VALIDACION DEL ANCHO
    public void setAncho(float ancho) {
        if (!Float.isFinite(ancho) || ancho < 0.5 || ancho > 5) {
            throw new IllegalArgumentException(
                    "El ancho debe estar entre 0,5 y 5 metros.");
        }
        this.ancho = ancho;
    }

    public float getAlto() {
        return alto;
    }

    // VALIDACION DEL ALTO
    public void setAlto(float alto) {
        if (!Float.isFinite(alto) || alto < 0.5 || alto > 5) {
            throw new IllegalArgumentException(
                    "El alto debe estar entre 0,5 y 5 metros.");
        }
        this.alto = alto;
    }

    public String getMaterial() {
        return material;
    }

    // RESTRICCION DE MATERIALES
    public void setMaterial(String material) {
        if (material == null ||
                (!material.equalsIgnoreCase("carton")
                        && !material.equalsIgnoreCase("madera")
                        && !material.equalsIgnoreCase("espuma"))) {

            throw new IllegalArgumentException(
                    "El material debe ser cartón, madera o espuma");
        }
        // Se guarda en mayúsculas para que coincida con la BD
        this.material = material.toUpperCase();
    }

    // TIPO PARA LA TABLA
    @Override
    public String getTipo() {
        return "Panel";
    }

    // CALCULO DE PRECIOS
    @Override
    public int calcularValor() {
        int recargo = 0;

        if (material.equals("MADERA")) {
            recargo = 5000;
        } else if (material.equals("ESPUMA")) {
            recargo = 3000;
        }
        return Math.round(ancho * alto * 2000 + recargo);
    }
}