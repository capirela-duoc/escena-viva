package cl.duoc.escenaviva.model;
import java.time.LocalDate;

public abstract class EncargoEscenografia implements IValorizable {

    // ATRIBUTOS
    private final String codigo;
    private String descripcion;
    private LocalDate fechaRegistro;
    private Estado estado;
    private CompaniaTeatral compania;

    // CONSTRUCTOR PARA UN ENCARGO NUEVO (FORMULARIO)
    public EncargoEscenografia(String codigo, String descripcion, CompaniaTeatral compania) {
        if (codigo == null || !codigo.matches("ESC-[0-9]{4}")) {
            throw new IllegalArgumentException("El código debe tener el formato ESC-0000");
        }

        this.codigo = codigo;
        setDescripcion(descripcion);
        this.fechaRegistro = LocalDate.now();
        this.estado = Estado.REGISTRADO;
        setCompania(compania);
    }

    // CONSTRUCTOR PARA RECONSTRUIR UN ENCARGO LEÍDO DESDE LA BD
    public EncargoEscenografia(String codigo, String descripcion,
                               LocalDate fechaRegistro, Estado estado,
                               CompaniaTeatral compania) {
        this(codigo, descripcion, compania);

        if (fechaRegistro == null) {
            throw new IllegalArgumentException("La fecha de registro es obligatoria");
        }
        this.fechaRegistro = fechaRegistro;
        setEstado(estado);
    }

    // OBTENER CODIGO (NO SE EDITA)
    public String getCodigo() {
        return codigo;
    }

    // OBTENER Y VALIDAR DESCRIPCION
    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción es obligatoria");
        }
        if (descripcion.trim().length() > 150) {
            throw new IllegalArgumentException("La descripción puede tener como máximo 150 caracteres");
        }
        this.descripcion = descripcion.trim();
    }

    // OBTENER LA FECHA DE REGISTRO
    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    // OBTENER Y VALIDAR EL ESTADO
    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado es obligatorio");
        }
        this.estado = estado;
    }

    public void setCompania(CompaniaTeatral compania) {
        if (compania == null) {
            throw new IllegalArgumentException("La compañía teatral es obligatoria");
        }
        this.compania = compania;
    }

    // METODO ABSTRACTO PARA MOSTRAR EL TIPO EN LA TABLA (RF2)
    public abstract String getTipo();

    // METODO ABSTRACTO PARA CALCULAR VALOR DEL ENCARGO
    @Override
    public abstract int calcularValor();

    public CompaniaTeatral getCompania() {
        return compania;
    }
}