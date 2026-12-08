package cl.duoc.escenaviva.model;

public class CompaniaTeatral {

// ATRIBUTOS
    private String codigo;
    private String nombre;

//CONSTRUCTOR
    public CompaniaTeatral(String codigo, String nombre) {
        setCodigo(codigo);
        setNombre(nombre);
    }

// OBTENER Y VALIDAR EL CODIGO INGRESADO
    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isEmpty()) {
            throw new IllegalArgumentException("El codigo de la compañia es obligatorio");
        }
        this.codigo = codigo;
    }

// OBTENER Y VALIDAR EL NOMBRE INGRESADO
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre de la compañia es obligatorio");
        }
        this.nombre = nombre;
    }
}
