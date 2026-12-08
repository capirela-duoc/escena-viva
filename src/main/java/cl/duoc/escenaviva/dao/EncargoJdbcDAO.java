package cl.duoc.escenaviva.dao;

import cl.duoc.escenaviva.config.ConexionBD;
import cl.duoc.escenaviva.model.CompaniaTeatral;
import cl.duoc.escenaviva.model.EncargoEscenografia;
import cl.duoc.escenaviva.model.EncargoPanel;
import cl.duoc.escenaviva.model.EncargoUtileria;
import cl.duoc.escenaviva.model.Estado;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EncargoJdbcDAO implements EncargoDAO {

    // READ: RF2, todos los encargos con su compañía (C4)
    @Override
    public List<EncargoEscenografia> listar() throws SQLException {

        List<EncargoEscenografia> encargos = new ArrayList<>();

        String sql = """
                SELECT encargo.codigo,
                       encargo.descripcion,
                       encargo.fecha_registro,
                       encargo.tipo,
                       encargo.estado,
                       encargo.ancho,
                       encargo.alto,
                       encargo.material,
                       encargo.objetos,
                       encargo.detalle,
                       compania.codigo AS compania_codigo,
                       compania.nombre AS compania_nombre
                FROM encargo
                JOIN compania
                  ON compania.codigo = encargo.compania_codigo
                ORDER BY encargo.codigo
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();

             PreparedStatement sentencia = conexion.prepareStatement(sql);

             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                EncargoEscenografia encargo = crearEncargo(resultado);

                encargos.add(encargo);
            }
        }

        return encargos;
    }

    // Convierte una fila de la BD en un EncargoPanel o un EncargoUtileria
    private EncargoEscenografia crearEncargo(ResultSet resultado) throws SQLException {

        String codigo =
                resultado.getString("codigo");
        String descripcion =
                resultado.getString("descripcion");
        LocalDate fechaRegistro =
                resultado.getDate("fecha_registro").toLocalDate();
        Estado estado =
                Estado.valueOf(resultado.getString("estado"));

        CompaniaTeatral companiaTeatral = new CompaniaTeatral(
                resultado.getString("compania_codigo"),
                resultado.getString("compania_nombre")
        );

        String tipo =
                resultado.getString("tipo");

        if ("PANEL".equals(tipo)) {
            float ancho =
                    resultado.getFloat("ancho");
            float alto =
                    resultado.getFloat("alto");
            String material =
                    resultado.getString("material");

            return new EncargoPanel(
                    codigo,
                    descripcion,
                    fechaRegistro,
                    estado,
                    companiaTeatral,
                    ancho,
                    alto,
                    material
            );
        }

        if ("UTILERIA".equals(tipo)) {
            int objetos =
                    resultado.getInt("objetos");
            String detalle =
                    resultado.getString("detalle");

            return new EncargoUtileria(
                    codigo,
                    descripcion,
                    fechaRegistro,
                    estado,
                    companiaTeatral,
                    objetos,
                    detalle
            );
        }

        throw new SQLException("Tipo de encargo desconocido: " + tipo);
    }

    // CREATE: RF1
    @Override
    public void registrar(EncargoEscenografia encargoEscenografia) throws SQLException {

        String sql = """
                INSERT INTO encargo
                (
                    codigo,
                    descripcion,
                    fecha_registro,
                    estado,
                    compania_codigo,
                    tipo,
                    ancho,
                    alto,
                    material,
                    objetos,
                    detalle
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();

             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(
                    1,
                    encargoEscenografia.getCodigo()
            );

            sentencia.setString(
                    2,
                    encargoEscenografia.getDescripcion()
            );

            sentencia.setDate(
                    3,
                    Date.valueOf(encargoEscenografia.getFechaRegistro())
            );

            sentencia.setString(
                    4,
                    encargoEscenografia.getEstado().name()
            );

            sentencia.setString(
                    5,
                    encargoEscenografia.getCompaniaTeatral().getCodigo()
            );

            // tipo, ancho, alto, material, objetos, detalle: posiciones 6 a 11
            completarDatosEspecificos(
                    sentencia,
                    encargoEscenografia,
                    6
            );

            sentencia.executeUpdate();
        }
    }

    // Llena el tipo y los datos propios de cada tipo desde la posición "inicio".
    // Los datos del otro tipo quedan en NULL.
    private void completarDatosEspecificos(PreparedStatement sentencia,
                                           EncargoEscenografia encargoEscenografia,
                                           int inicio) throws SQLException {

        if (encargoEscenografia instanceof EncargoPanel panel) {

            sentencia.setString(inicio, "PANEL");
            sentencia.setDouble(inicio + 1, panel.getAncho());
            sentencia.setDouble(inicio + 2, panel.getAlto());
            sentencia.setString(inicio + 3, panel.getMaterial());
            sentencia.setNull(inicio + 4, Types.INTEGER);   // objetos
            sentencia.setNull(inicio + 5, Types.VARCHAR);   // detalle

        } else if (encargoEscenografia instanceof EncargoUtileria utileria) {

            sentencia.setString(inicio, "UTILERIA");
            sentencia.setNull(inicio + 1, Types.DECIMAL);   // ancho
            sentencia.setNull(inicio + 2, Types.DECIMAL);   // alto
            sentencia.setNull(inicio + 3, Types.VARCHAR);   // material
            sentencia.setInt(inicio + 4, utileria.getObjetos());
            sentencia.setString(inicio + 5, utileria.getDetalle());

        } else {

            throw new SQLException("Tipo de encargo no soportado.");
        }
    }

    @Override
    public void actualizar(EncargoEscenografia encargo)
            throws SQLException {

        // El código solo va en el WHERE: no se puede modificar (C5)
        String sql = """
            UPDATE encargo
               SET descripcion = ?,
                   estado = ?,
                   compania_codigo = ?,
                   tipo = ?,
                   ancho = ?,
                   alto = ?,
                   material = ?,
                   objetos = ?,
                   detalle = ?
             WHERE codigo = ?
            """;

        try (Connection conexion =
                     ConexionBD.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setString(
                    1,
                    encargo.getDescripcion()
            );

            sentencia.setString(
                    2,
                    encargo.getEstado().name()
            );

            sentencia.setString(
                    3,
                    encargo.getCompania().getCodigo()
            );

            // tipo, ancho, alto, material, objetos, detalle: posiciones 4 a 9
            completarDatosEspecificos(
                    sentencia,
                    encargo,
                    4
            );

            sentencia.setString(
                    10,
                    encargo.getCodigo()
            );

            int filas =
                    sentencia.executeUpdate();

            if (filas == 0) {

                throw new SQLException(
                        "No existe el encargo "
                                + encargo.getCodigo()
                );
            }
        }
    }

    @Override
    public void eliminar(String codigo)
            throws SQLException {

        String sql = """
            DELETE FROM encargo
             WHERE codigo = ?
            """;

        try (Connection conexion =
                     ConexionBD.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setString(
                    1,
                    codigo
            );

            int filas =
                    sentencia.executeUpdate();

            if (filas == 0) {

                throw new SQLException(
                        "No existe el encargo "
                                + codigo
                );
            }
        }
    }
}

