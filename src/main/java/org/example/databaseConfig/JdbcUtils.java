package org.example.databaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

/** Utilidades para reducir el código repetitivo de JDBC. Siempre se usan PreparedStatement. */
public final class JdbcUtils {

    private JdbcUtils() {
    }

    public static int actualizar(Connection conn, String sql, SqlConsumer<PreparedStatement> parametros)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            parametros.accept(ps);
            return ps.executeUpdate();
        }
    }

    /** Inserta una fila y devuelve el id autogenerado. */
    public static int insertar(Connection conn, String sql, SqlConsumer<PreparedStatement> parametros)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            parametros.accept(ps);
            ps.executeUpdate();
            return leerIdGenerado(ps);
        }
    }

    private static int leerIdGenerado(PreparedStatement ps) throws SQLException {
        try (ResultSet claves = ps.getGeneratedKeys()) {
            if (claves.next()) {
                return claves.getInt(1);
            }
            throw new SQLException("La base de datos no devolvió el id generado");
        }
    }

    public static void setStringOpcional(PreparedStatement ps, int indice, String valor) throws SQLException {
        if (valor == null || valor.isBlank()) {
            ps.setNull(indice, Types.VARCHAR);
        } else {
            ps.setString(indice, valor);
        }
    }

    public static void setBooleanOpcional(PreparedStatement ps, int indice, Boolean valor) throws SQLException {
        if (valor == null) {
            ps.setNull(indice, Types.BOOLEAN);
        } else {
            ps.setBoolean(indice, valor);
        }
    }

    public static Boolean getBooleanOpcional(ResultSet rs, String columna) throws SQLException {
        boolean valor = rs.getBoolean(columna);
        return rs.wasNull() ? null : valor;
    }
}
