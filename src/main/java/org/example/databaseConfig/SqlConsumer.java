package org.example.databaseConfig;

import java.sql.SQLException;

@FunctionalInterface
public interface SqlConsumer<T> {
    void accept(T entrada) throws SQLException;
}
