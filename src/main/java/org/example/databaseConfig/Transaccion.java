package org.example.databaseConfig;


import org.example.controlador.dao.DaoException;

import java.sql.Connection;
import java.sql.SQLException;

/** Ejecuta una operación JDBC dentro de una transacción: commit si va bien, rollback si falla. */
public final class Transaccion {

    private Transaccion() {
    }

    public static <R> R ejecutar(SqlFunction<Connection, R> operacion) {
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            return ejecutarYConfirmar(conn, operacion);
        } catch (SQLException e) {
            throw new DaoException("Error de base de datos: " + e.getMessage(), e);
        }
    }

    private static <R> R ejecutarYConfirmar(Connection conn, SqlFunction<Connection, R> operacion)
            throws SQLException {
        try {
            R resultado = operacion.apply(conn);
            conn.commit();
            return resultado;
        } catch (SQLException | RuntimeException e) {
            conn.rollback();
            throw e;
        }
    }
}
