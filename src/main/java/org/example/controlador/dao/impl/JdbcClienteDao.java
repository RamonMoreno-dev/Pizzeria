package org.example.controlador.dao.impl;

import org.example.controlador.dao.ClienteDao;
import org.example.databaseConfig.JdbcUtils;
import org.example.databaseConfig.SqlConsumer;
import org.example.databaseConfig.Transaccion;
import org.example.model.cliente.*;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class JdbcClienteDao implements ClienteDao {
    private static final String SELECT =
            "SELECT id, nombre, dni, email, password, direccion, telefono FROM cliente";
    private static final String INSERT =
            "INSERT INTO cliente (nombre, dni, email, password, direccion, telefono) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE cliente SET nombre = ?, dni = ?, email = ?, password = ?, direccion = ?, telefono = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM cliente WHERE id = ?";

    private static final JdbcClienteDao INSTANCE = new JdbcClienteDao();

    private JdbcClienteDao() {
    }

    public static JdbcClienteDao getInstance() {
        return INSTANCE;
    }

    @Override
    public Cliente save(Cliente cliente) {
        return Transaccion.ejecutar(conn -> {
            cliente.setId(JdbcUtils.insertar(conn, INSERT, ps -> asignarCampos(ps, cliente)));
            return cliente;
        });
    }

    @Override
    public Optional<Cliente> findById(int id) {
        return consultar(SELECT + " WHERE id = ?", ps -> ps.setInt(1, id)).stream().findFirst();
    }

    @Override
    public Optional<Cliente> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        return consultar(SELECT + " WHERE LOWER(email) = LOWER(?)", ps -> ps.setString(1, email)).stream().findFirst();
    }

    @Override
    public List<Cliente> findAll() {
        return consultar(SELECT + " ORDER BY id", ps -> { });
    }

    @Override
    public boolean update(Cliente cliente) {
        return Transaccion.ejecutar(conn -> JdbcUtils.actualizar(conn, UPDATE, ps -> {
            asignarCampos(ps, cliente);
            ps.setInt(7, cliente.getId());
        }) > 0);
    }

    @Override
    public boolean delete(int id) {
        return Transaccion.ejecutar(conn -> JdbcUtils.actualizar(conn, DELETE, ps -> ps.setInt(1, id)) > 0);
    }

    /** Mapea una fila con las columnas id, nombre, dni, email, password, direccion y telefono. */
    static Cliente mapear(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(rs.getInt("id"), rs.getString("nombre"),rs.getString("dni"), rs.getString("telefono"),
                rs.getString("email"), rs.getString("direccion"),   rs.getString("password") );
        return cliente;
    }

    private void asignarCampos(PreparedStatement ps, Cliente cliente) throws SQLException {
        ps.setString(1, cliente.getNombre());
        ps.setString(2, cliente.getDni());
        ps.setString(3, cliente.getEmail());
        ps.setString(4, cliente.getPassword());
        JdbcUtils.setStringOpcional(ps, 5, cliente.getDireccion());
        JdbcUtils.setStringOpcional(ps, 6, cliente.getTelefono());

    }

    private List<Cliente> consultar(String sql, SqlConsumer<PreparedStatement> parametros) {
        return Transaccion.ejecutar(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                parametros.accept(ps);
                return leerClientes(ps);
            }
        });
    }

    private List<Cliente> leerClientes(PreparedStatement ps) throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapear(rs));
            }
        }
        return clientes;
    }
}
