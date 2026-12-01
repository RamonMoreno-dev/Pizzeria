package org.example.databaseConfig;

import org.example.controlador.dao.DaoException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Singleton que entrega conexiones a la base de datos configurada en db.properties. */
public final class DatabaseConnection {
    private static final String FICHERO = "db.properties";
    private static final DatabaseConnection INSTANCE = new DatabaseConnection();

    private final String url;
    private final String usuario;
    private final String password;

    private DatabaseConnection() {
        Properties propiedades = cargarPropiedades();
        this.url = propiedades.getProperty("db.url", "jdbc:mysql://localhost:3306/pizzeria-jdbc");
        this.usuario = propiedades.getProperty("db.user", "root");
        this.password = propiedades.getProperty("db.password", "mcchip12");
    }

    public static DatabaseConnection getInstance() {
        return INSTANCE;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, usuario, password);
    }

    private static Properties cargarPropiedades() {
        Properties propiedades = new Properties();
        try (InputStream in = DatabaseConnection.class.getClassLoader().getResourceAsStream(FICHERO)) {
            if (in != null) {
                propiedades.load(in);
            }
        } catch (IOException e) {
            throw new DaoException("No se pudo leer " + FICHERO, e);
        }
        return propiedades;
    }
}
