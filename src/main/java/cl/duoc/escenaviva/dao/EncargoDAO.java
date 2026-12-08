package cl.duoc.escenaviva.dao;

import cl.duoc.escenaviva.model.EncargoEscenografia;

import java.sql.SQLException;
import java.util.List;

public interface EncargoDAO {
    List<EncargoEscenografia>listar() throws SQLException;

    void registrar(EncargoEscenografia encargoEscenografia)
            throws SQLException;

    void actualizar(EncargoEscenografia encargoEscenografia)
            throws SQLException;

    void eliminar(String codigo)
            throws SQLException;
}
