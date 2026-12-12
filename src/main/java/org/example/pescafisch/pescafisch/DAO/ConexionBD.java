package org.example.pescafisch.pescafisch.DAO;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Entrega conexiones a MySQL usando los datos de db.properties
 * (src/main/resources/db.properties, que no se sube a GitHub).
 *
 * Contenido esperado de db.properties:
 *   url=jdbc:mysql://localhost:3306/pescafisch
 *   usuario=root
 *   clave=su_clave
 */
public class ConexionBD {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = ConexionBD.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new IllegalStateException(
                        "No se encontró db.properties en src/main/resources.");
            }
            PROPS.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer db.properties.", e);
        }
    }

    private ConexionBD() {
    }

    /** Abre una conexión nueva. Quien la pida debe cerrarla (try-with-resources). */
    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(
                PROPS.getProperty("url"),
                PROPS.getProperty("usuario"),
                PROPS.getProperty("clave"));
    }
}