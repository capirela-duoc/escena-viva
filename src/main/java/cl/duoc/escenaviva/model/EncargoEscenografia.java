package cl.duoc.escenaviva.model;
import java.time.LocalDate;

public abstract class EncargoEscenografia implements IValorizable{

// ATRIBUTOS
    private final String codigo;
    private String descripcion;
    private LocalDate fechaRegistro;
    private Estado estado;
    private CompaniaTeatral compania;

// CONSTRUCTOR
    public EncargoEscenografia(String codigo, String descripcion, CompaniaTeatral compania) {
        if (codigo == null || !codigo.matches("ESC-[0-9]{4}")){
            throw new IllegalArgumentException("El codigo debe tener el formato ESC-0000");
        }

        this.codigo = codigo;
        setDescripcion(descripcion);
        this.fechaRegistro = LocalDate.now();
        this.estado = Estado.REGISTRADO;
        setCompania(compania);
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
        if (descripcion == null || !descripcion.isBlank()){
            throw new IllegalArgumentException("El descripcion es obligatoria");
        }
        this.descripcion = descripcion;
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
        if (estado == null){
            throw new IllegalArgumentException("El estado es obligatoria");
        }
        this.estado = estado;
    }

// OBTENER Y VALIDAR LA COMPAÑIA TEATRAL
    public CompaniaTeatral getCompaniaTeatral() {
        return compania;
    }

    public void setCompania(CompaniaTeatral compania) {
        if (compania == null){
            throw new IllegalArgumentException("El compania teatrales obligatoria");
        }
        this.compania = compania;
    }

// METODO ABSTRACTO PARA CALCULAR VALOR DEL ENCARGO
    @Override
    public abstract int calcularValor();
}
