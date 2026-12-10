package cl.duoc.escenaviva.repository;

import cl.duoc.escenaviva.dao.EncargoDAO;
import cl.duoc.escenaviva.model.EncargoEscenografia;
import cl.duoc.escenaviva.model.Estado;

import java.util.ArrayList;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class EncargoRepository {
    // Límites de la ficha del caso (solo si te tocó R2 o R3)
    private static final int MAX_POR_COMPANIA = 5;       // R2
    private static final int MAX_ACTIVOS_POR_TIPO = 8;   // R3

    private final EncargoDAO dao;

    public EncargoRepository(EncargoDAO dao) {
        this.dao = Objects.requireNonNull(dao);
    }

    private final List<EncargoEscenografia> encargos =
            new ArrayList<>();

    // cargar datos desde la bd
    public void cargar() throws  SQLException {
        List<EncargoEscenografia> encargosCargados = dao.listar();

        encargos.clear();
        encargos.addAll(encargosCargados);
    }


    // READ: devuelve una copia no modificable de la lista en memoria
    // (cargada desde la BD con cargar()), para que nadie la altere
    // sin pasar por agregar, actualizar o eliminar
    public List<EncargoEscenografia> listar() {
        return List.copyOf(encargos);
    }

    public List<EncargoEscenografia> buscar(String texto) {
        if(texto == null || texto.isBlank()) {
            return listar();
        }

        String filtro = texto.trim().toLowerCase();

        List<EncargoEscenografia> resultado = new ArrayList<>();

        for (EncargoEscenografia encargo : encargos) {
            String codigo =
                    encargo.getCodigo().toLowerCase();

            String nombreCompania =
                    encargo.getCompania().getNombre().toLowerCase();

            if (codigo.contains(filtro) || nombreCompania.contains(filtro)) {
                resultado.add(encargo);
            }
        }

        return  resultado;
    }

    public void agregar(EncargoEscenografia nuevoEncargo) throws SQLException {
        Objects.requireNonNull(nuevoEncargo);

        if (buscarIndice(nuevoEncargo.getCodigo()) >= 0) {
            throw new IllegalArgumentException(
                    "Ya existe un encargo con código: " +
                            nuevoEncargo.getCodigo()
            );
        }

        if (nuevoEncargo.getEstado() != Estado.REGISTRADO) {
            throw new IllegalArgumentException(
                    "Un encargo nuevo debe partir en estado 'Registrado'"
            );
        }

        validarLimitePorCompania(nuevoEncargo);   // R2
        validarCapacidadPorTipo(nuevoEncargo);    // R3

        dao.registrar(nuevoEncargo);
        encargos.add(nuevoEncargo);
    }

    public void actualizar(EncargoEscenografia encargoActualizado) throws SQLException {
        Objects.requireNonNull(encargoActualizado);

        int indice = buscarIndice(encargoActualizado.getCodigo());

        if (indice < 0) {
            throw new IllegalArgumentException(
                    "No existe el encargo " +
                            encargoActualizado.getCodigo()
            );
        }

        EncargoEscenografia encargoAnterior = encargos.get(indice);

        validarEstadoAvanceEncargo(encargoAnterior, encargoActualizado);   // R1
        validarLimitePorCompania(encargoActualizado);        // R2
        validarCapacidadPorTipo(encargoActualizado);         // R3

        dao.actualizar(encargoActualizado);
        encargos.set(indice, encargoActualizado);   // la tabla muestra el cambio
    }

    public void eliminar(String codigo) throws  SQLException {
        int indice = buscarIndice(codigo);

        if (indice < 0) {
            throw  new IllegalArgumentException(
                    "No existe el encargo " + codigo
            );
        }

        validarNoCerrado(encargos.get(indice), "eliminar");   // R1

        dao.eliminar(codigo);
        encargos.remove(indice);
    }

    private int buscarIndice(String codigo) {

        for (int i = 0; i < encargos.size(); i++) {

            if (encargos.get(i)
                    .getCodigo()
                    .equalsIgnoreCase(codigo)) {

                return i;
            }
        }

        return -1;
    }

    // R1 Avance de estado
    private void validarNoCerrado(EncargoEscenografia encargoEscenografia, String accion) {

        if (encargoEscenografia.getEstado() == Estado.CERRADO) {
            throw new IllegalArgumentException(
                    "No se puede " + accion + " un encargo en estado Cerrado"
            );
        }
    }

    private void validarEstadoAvanceEncargo(EncargoEscenografia encargoAnterior,
                                            EncargoEscenografia encargoActualizado) {
        validarNoCerrado(encargoAnterior, "editar");

        int posicionEstadoAnterior =
                encargoAnterior.getEstado().ordinal();

        int posicionEstadoNuevo =
                encargoActualizado.getEstado().ordinal();

        if (posicionEstadoNuevo != posicionEstadoAnterior
                && posicionEstadoNuevo != posicionEstadoAnterior +1) {
            throw new IllegalArgumentException(
                    "El estado sólo puede avanzar al siguiente: "
                            +  Estado.values()[posicionEstadoAnterior + 1]);
        }
    }

    // R2 Límite por entidad relacionada - R4 Descuento por cantidad
    // codigoExcluir: al editar, no se cuenta el propio encargo
    private int contarPorCompania(String codigoCompania,
                                  String codigoExcluir) {

        int cantidad = 0;

        for (EncargoEscenografia encargo : encargos) {

            boolean mismaCompania = encargo.getCompania()
                    .getCodigo()
                    .equalsIgnoreCase(codigoCompania);

            boolean esExcluido = encargo.getCodigo()
                    .equalsIgnoreCase(codigoExcluir);

            if (mismaCompania && !esExcluido) {
                cantidad++;
            }
        }

        return cantidad;
    }

    // R2: máximo 5 encargos por compañía
    private void validarLimitePorCompania(EncargoEscenografia encargo) {

        int cantidad = contarPorCompania(
                encargo.getCompania().getCodigo(),
                encargo.getCodigo()
        );

        if (cantidad >= MAX_POR_COMPANIA) {
            throw new IllegalArgumentException(
                    "La compañía " + encargo.getCompania().getNombre()
                            + " ya tiene el máximo de "
                            + MAX_POR_COMPANIA + " encargos"
            );
        }
    }

    // R3 máximo 8 activos por tipo (sin contar Cerrado)
    // R3: máximo 8 encargos activos por tipo (sin contar los Cerrados)
    private void validarCapacidadPorTipo(EncargoEscenografia encargo) {

        // Si el encargo queda Cerrado, no ocupa capacidad
        if (encargo.getEstado() == Estado.CERRADO) {
            return;
        }

        int activos = 0;

        for (EncargoEscenografia otro : encargos) {

            boolean mismoTipo =
                    otro.getTipo().equals(encargo.getTipo());

            boolean activo =
                    otro.getEstado() != Estado.CERRADO;

            boolean esElMismo =
                    otro.getCodigo().equalsIgnoreCase(encargo.getCodigo());

            if (mismoTipo && activo && !esElMismo) {
                activos++;
            }
        }

        if (activos >= MAX_ACTIVOS_POR_TIPO) {
            throw new IllegalArgumentException(
                    "No hay capacidad: ya hay " + MAX_ACTIVOS_POR_TIPO
                            + " encargos activos de tipo " + encargo.getTipo()
            );
        }
    }

    // R4 10 % de descuento con 3 o más encargos
    // Úsalo en la tabla para mostrar el valor calculado
    public int calcularValorFinal(EncargoEscenografia encargo) {

        int valor = encargo.calcularValor();   // polimorfismo

        int cantidad = contarPorCompania(
                encargo.getCompania().getCodigo(),
                null
        );

        if (cantidad >= 3) {
            return (int) Math.round(valor * 0.9);
        }

        return valor;
    }
}
