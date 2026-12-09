package cl.duoc.escenaviva.dao;

import cl.duoc.escenaviva.config.ConexionBD;
import cl.duoc.escenaviva.model.CompaniaTeatral;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class CompaniaJdbcDAO implements CompaniaDAO {
    @Override
    public List<CompaniaTeatral> listar() throws SQLException {

        List<CompaniaTeatral> companiaTeatralList = new ArrayList<>();

       String sql = """
            SELECt codigo, 
                    nombre 
            FROM compania 
            ORDER BY nombre
               """;

       try (Connection conexion =
                    ConexionBD.obtenerConexion();

            PreparedStatement sentencia =
                    conexion.prepareStatement(sql);

            ResultSet resultado =
                    sentencia.executeQuery()) {

           while (resultado.next()) {
               CompaniaTeatral companiaTeatral = new CompaniaTeatral(
                       resultado.getString("codigo"),
                       resultado.getString("nombre")
               );

               companiaTeatralList.add(companiaTeatral);

           }
       }

        return companiaTeatralList;
    }

    @Override
    public void agregar(CompaniaTeatral companiaTeatral) throws SQLException {
        String sql = """
                INSERT into compania (codigo, nombre)
                VALUES (?,?)
                """;

        try (Connection conexion =
                     ConexionBD.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

                sentencia.setString(1, companiaTeatral.getCodigo());

                sentencia.setString(2,companiaTeatral.getNombre());

                sentencia.executeUpdate();

        }
    }
}
