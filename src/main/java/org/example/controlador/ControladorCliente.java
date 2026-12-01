package org.example.controlador;

import org.example.controlador.dao.ClienteDao;
import org.example.controlador.dao.impl.JdbcClienteDao;
import org.example.model.cliente.Cliente;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ControladorCliente {
    private final ClienteDao clienteDao;

    // Constructor por defecto: usa MySQL mediante JDBC.
    public ControladorCliente() {
        this(JdbcClienteDao.getInstance());
    }

    // Constructor con inyección de dependencias: facilita pruebas y desacopla la persistencia.
    public ControladorCliente(ClienteDao clienteDao) {
        if (clienteDao == null) {
            throw new IllegalArgumentException("El DAO de clientes es obligatorio.");
        }
        this.clienteDao = clienteDao;
    }

    public Cliente signUp(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente es obligatorio.");
        }
        if (cliente.getEmail() == null) {
            throw new IllegalArgumentException("El email es obligatorio.");
        }
        if (cliente.getPassword() == null || cliente.getPassword().isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria.");
        }
        if (clienteDao.findByEmail(cliente.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un cliente con el email " + cliente.getEmail());
        }

        return clienteDao.save(cliente);
    }

    public Optional<Cliente> login(Cliente clienteBuscado) {
        if (clienteBuscado == null || clienteBuscado.getEmail() == null
                || clienteBuscado.getPassword() == null) {
            return Optional.empty();
        }

        Optional<Cliente> encontrado = clienteDao.findByEmail(clienteBuscado.getEmail());
        if (encontrado.isPresent() && clienteBuscado.getPassword().equals(encontrado.get().getPassword())) {
            return encontrado;
        }
        return Optional.empty();
    }

    public boolean actualizarCliente(Cliente cliente) {
        if (cliente == null) {
            return false;
        }

        Optional<Cliente> mismoEmail = clienteDao.findByEmail(cliente.getEmail());
        if (mismoEmail.isPresent() && mismoEmail.get().getId() != cliente.getId()) {
            throw new IllegalArgumentException("Ya existe un cliente con el email " + cliente.getEmail());
        }

        return clienteDao.update(cliente);
    }

    public Optional<Cliente> buscarPorId(int id) {
        return clienteDao.findById(id);
    }

    public boolean eliminarCliente(int id) {
        return clienteDao.delete(id);
    }

    public List<Cliente> listarClientes() {
        return new ArrayList<>(clienteDao.findAll());
    }
}
