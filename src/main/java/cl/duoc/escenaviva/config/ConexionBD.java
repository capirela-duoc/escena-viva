package cl.duoc.escenaviva.config;

import java.io.IOException;
import java.io.InputStream;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import java.util.Properties;

public class ConexionBD {

    private static final String ARCHIVO =
            "/database.properties.example";

    private ConexionBD() {
    }

    public static Connection obtenerConexion()
            throws SQLException {

        Properties propiedades =
                cargarPropiedades();

        String url =
                propiedades.getProperty("db.url");

        String usuario =
                propiedades.getProperty("db.user");

        String password =
                propiedades.getProperty("db.password");

        return DriverManager.getConnection(
                url,
                usuario,
                password
        );
    }

    private static Properties cargarPropiedades() {

        Properties propiedades =
                new Properties();

        try (InputStream input =
                     ConexionBD.class
                             .getResourceAsStream(ARCHIVO)) {

            if (input == null) {

                throw new IllegalStateException(
                        "No se encontró "
                                + "database.properties.example"
                );
            }

            propiedades.load(input);

            return propiedades;

        } catch (IOException e) {

            throw new IllegalStateException(
                    "No fue posible cargar "
                            + "database.properties.example",
                    e
            );
        }
    }
}
