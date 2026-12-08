package cl.duoc.escenaviva.dao;

import cl.duoc.escenaviva.model.CompaniaTeatral;

import java.sql.SQLException;
import java.util.List;

public interface CompaniaDAO {
    List<CompaniaTeatral> listar()
            throws SQLException;

    void agregar(CompaniaTeatral companiaTeatral)
            throws SQLException;

}
