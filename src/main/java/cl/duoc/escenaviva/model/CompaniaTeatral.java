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
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código de la compañía es obligatorio");
        }
        if (codigo.trim().length() > 10) {
            throw new IllegalArgumentException("El código de la compañía puede tener como máximo 10 caracteres");
        }
        this.codigo = codigo.trim();
    }

    // OBTENER Y VALIDAR EL NOMBRE INGRESADO
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la compañía es obligatorio");
        }
        if (nombre.trim().length() > 80) {
            throw new IllegalArgumentException("El nombre de la compañía puede tener como máximo 80 caracteres");
        }
        this.nombre = nombre.trim();
    }

    // TEXTO QUE SE MUESTRA EN EL COMBOBOX DEL FORMULARIO
    @Override
    public String toString() {
        return nombre + " (" + codigo + ")";
    }
}
