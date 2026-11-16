package org.example.controlador.dao;

import java.util.List;
import java.util.Optional;

public interface Dao<T> {
    T save(T entidad);

    Optional<T> findById(int id);

    List<T> findAll();

    boolean update(T entidad);

    boolean delete(int id);
}
