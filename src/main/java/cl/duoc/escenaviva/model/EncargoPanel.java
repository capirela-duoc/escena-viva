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

    public void setAncho(float ancho) {
        this.ancho = ancho;
    }

    public float getAlto() {
        return alto;
    }

    public void setAlto(float alto) {
        this.alto = alto;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }
}
