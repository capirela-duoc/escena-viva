package cl.duoc.escenaviva.model;
import java.time.LocalDate;

public class EncargoPanel extends EncargoEscenografia {
    private float ancho;
    private float alto;
    private String material;

    public EncargoPanel(String codigo, String descripcion, LocalDate fechaRegistro, String estado, String compania, float alto, float ancho, String material) {
        super(codigo, descripcion, fechaRegistro, estado, compania);

        setAlto(alto);
        setAncho(ancho);
        setMaterial(material);
    }

    public float getAncho() {
        return ancho;
    }

    //VALIDACIÓN DEL ANCHO
    public void setAncho(float ancho) {
        if (!Float.isFinite(ancho) || ancho < 0.5 || ancho > 5) {
            throw new IllegalArgumentException(
                    "El ancho debe ser entre 0,5 y 5 metros.");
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
                    "El alto debe ser entre 0,5 y 5 metros.");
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
                && material.equalsIgnoreCase("madera")
                && material.equalsIgnoreCase("espuma"))) {

            throw new IllegalArgumentException(
                    "El materia debe ser carton, madera o espuma");
        }
        this.material = material;
    }

// CALCULO DE PRECIOS
    public int calcularValor(){
        int recargo = 0;

        if(material.equalsIgnoreCase("madera")) {
            recargo = 5000;}
        else if(material.equalsIgnoreCase("espuma")) {
            recargo = 3000;
        }
        return Math.round(ancho*alto*2000 + recargo);
    }
}
