package org.example.databaseConfig;

import java.sql.SQLException;

@FunctionalInterface
public interface SqlFunction<T, R> {
    R apply(T entrada) throws SQLException;
}
