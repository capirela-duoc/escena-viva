package cl.duoc.escenaviva.repository;

import cl.duoc.escenaviva.dao.EncargoDAO;
import cl.duoc.escenaviva.model.EncargoEscenografia;
import cl.duoc.escenaviva.model.Estado;

import java.util.ArrayList;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class EncargoRepository {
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
}
