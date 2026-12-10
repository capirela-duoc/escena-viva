package cl.duoc.escenaviva.repository;

import cl.duoc.escenaviva.dao.CompaniaDAO;
import cl.duoc.escenaviva.model.CompaniaTeatral;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CompaniaRepository {
    private final CompaniaDAO dao;

    private final List<CompaniaTeatral> companiaTeatralList = new ArrayList<>();

    public CompaniaRepository(CompaniaDAO dao) {
        this.dao = Objects.requireNonNull(dao);
    }


    // cargar desde la bd
    public void cargar() throws SQLException {
        List<CompaniaTeatral> companiasCargadas = dao.listar();

        companiaTeatralList.clear();
        companiaTeatralList.addAll(companiasCargadas);
    }

    public List<CompaniaTeatral> listar() {
        return List.copyOf(companiaTeatralList);
    }


    private int buscarIndice(String codigo) {

        for (int i = 0; i < companiaTeatralList.size(); i++) {

            if (companiaTeatralList.get(i)
                    .getCodigo()
                    .equalsIgnoreCase(codigo)) {

                return i;
            }
        }

        return -1;
    }

    public void agregar(CompaniaTeatral nuevaCompania) throws SQLException {
        Objects.requireNonNull(nuevaCompania);

        if(buscarIndice(nuevaCompania.getCodigo()) >= 0) {
            throw  new IllegalArgumentException(
                    "Ya existe una compañía con el código: "
                            + nuevaCompania.getCodigo());
        }

        dao.agregar(nuevaCompania);
        companiaTeatralList.add(nuevaCompania);
    }
}
