package cl.duoc.escenaviva.model;
import java.time.LocalDate;

public class EncargoUtileria extends EncargoEscenografia {
    private int objetos;
    private String detalle;

    public EncargoUtileria( String codigo, String descripcion,
                            LocalDate fechaRegistro, String estado,
                            String compania, int objetos,
                            String detalle) {
        super(codigo, descripcion, fechaRegistro, estado, compania);

        setObjetos(objetos);
        setDetalle(detalle);
    }

    public int getObjetos(){
        return objetos;
    }

// VALIDACION CANTIDAD DE OBJETOS (1-20)
    public void setObjetos(int objetos){
        if (objetos < 1 || objetos > 20){
            throw new IllegalArgumentException("La cantidad de objetos debe estar entre 1 y 20");
        }
        this.objetos = objetos;
    }

    public String getDetalle(){
        return detalle;
    }

// VALIDACION DEL DETALLE DE UTILERIA
    public void setDetalle(String detalle){
        if (detalle == null ||
                (!detalle.equalsIgnoreCase("simple")
                && !detalle.equalsIgnoreCase("medio")
                && !detalle.equalsIgnoreCase("complejo"))){

            throw new IllegalArgumentException(
                    "El detalle debe ser simple, medio o complejo");
        }
        this.detalle = detalle;
    }

// CALCULAR VALOR Y RECARGO POR DETALLE
    public int calcularValor(){
        int recargo = 0;

        if(detalle.equalsIgnoreCase("medio")){
            recargo = 5000;
        } else if(detalle.equalsIgnoreCase("complejo")){
            recargo = 10000;
        }
        return objetos * 3000 + recargo;
    }



}
