package cl.duoc.escenaviva.model;
import java.time.LocalDate;

public class EncargoUtileria extends EncargoEscenografia {

    // ATRIBUTOS
    private int objetos;
    private String detalle;

    // CONSTRUCTOR PARA UN ENCARGO NUEVO (FORMULARIO)
    public EncargoUtileria(String codigo, String descripcion,
                           CompaniaTeatral compania, int objetos,
                           String detalle) {
        super(codigo, descripcion, compania);

        setObjetos(objetos);
        setDetalle(detalle);
    }

    // CONSTRUCTOR PARA RECONSTRUIR UN ENCARGO LEÍDO DESDE LA BD
    public EncargoUtileria(String codigo, String descripcion,
                           LocalDate fechaRegistro, Estado estado,
                           CompaniaTeatral compania, int objetos,
                           String detalle) {
        super(codigo, descripcion, fechaRegistro, estado, compania);

        setObjetos(objetos);
        setDetalle(detalle);
    }

    public int getObjetos() {
        return objetos;
    }

    // VALIDACION CANTIDAD DE OBJETOS (1-20)
    public void setObjetos(int objetos) {
        if (objetos < 1 || objetos > 20) {
            throw new IllegalArgumentException("La cantidad de objetos debe estar entre 1 y 20");
        }
        this.objetos = objetos;
    }

    public String getDetalle() {
        return detalle;
    }

    // VALIDACION DEL DETALLE DE UTILERIA
    public void setDetalle(String detalle) {
        if (detalle == null ||
                (!detalle.equalsIgnoreCase("simple")
                        && !detalle.equalsIgnoreCase("medio")
                        && !detalle.equalsIgnoreCase("complejo"))) {

            throw new IllegalArgumentException(
                    "El detalle debe ser simple, medio o complejo");
        }
        // Se guarda en mayúsculas para que coincida con la BD
        this.detalle = detalle.toUpperCase();
    }

    // TIPO PARA LA TABLA
    @Override
    public String getTipo() {
        return "Utilería";
    }

    // CALCULAR VALOR Y RECARGO POR DETALLE
    @Override
    public int calcularValor() {
        int recargo = 0;

        if (detalle.equals("MEDIO")) {
            recargo = 5000;
        } else if (detalle.equals("COMPLEJO")) {
            recargo = 10000;
        }
        return objetos * 3000 + recargo;
    }
}