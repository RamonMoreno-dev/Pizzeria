package org.example.controlador.dao;

import org.example.model.Cliente;

import java.util.Optional;

public interface ClienteDao extends Dao<Cliente> {
    Optional<Cliente> findByEmail(String email);
}
