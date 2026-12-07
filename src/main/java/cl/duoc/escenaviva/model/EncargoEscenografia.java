package cl.duoc.escenaviva.model;
import java.time.LocalDate;

public abstract class EncargoEscenografia {
    private String codigo;
    private String descripcion;
    private LocalDate fechaRegistro;
    private String estado;
    private String compania;

    public EncargoEscenografia(String codigo, String descripcion, LocalDate fechaRegistro, String estado, String compania) {
        setCodigo(codigo);
        setDescripcion(descripcion);
        setFechaRegistro(fechaRegistro);
        setEstado(estado);
        setCompania(compania);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getCompania() {
        return compania;
    }

    public void setCompania(String compania) {
        this.compania = compania;
    }
}
