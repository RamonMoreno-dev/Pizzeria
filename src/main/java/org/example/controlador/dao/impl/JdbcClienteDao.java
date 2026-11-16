package org.example.controlador.dao.impl;

import com.pizzeria.dao.ClienteDao;
import com.pizzeria.db.JdbcUtils;
import com.pizzeria.db.SqlConsumer;
import com.pizzeria.db.Transaccion;
import com.pizzeria.model.Cliente;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class JdbcClienteDao implements ClienteDao {
    private static final String SELECT =
            "SELECT id, nombre, email, password, direccion, telefono FROM cliente";
    private static final String INSERT =
            "INSERT INTO cliente (nombre, email, password, direccion, telefono) VALUES (?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE cliente SET nombre = ?, email = ?, password = ?, direccion = ?, telefono = ? WHERE id = ?";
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
        return consultar(SELECT + " WHERE email = ?", ps -> ps.setString(1, email)).stream().findFirst();
    }

    @Override
    public List<Cliente> findAll() {
        return consultar(SELECT + " ORDER BY id", ps -> { });
    }

    @Override
    public boolean update(Cliente cliente) {
        return Transaccion.ejecutar(conn -> JdbcUtils.actualizar(conn, UPDATE, ps -> {
            asignarCampos(ps, cliente);
            ps.setInt(6, cliente.getId());
        }) > 0);
    }

    @Override
    public boolean delete(int id) {
        return Transaccion.ejecutar(conn -> JdbcUtils.actualizar(conn, DELETE, ps -> ps.setInt(1, id)) > 0);
    }

    /** Mapea una fila con las columnas id, nombre, email, password, direccion y telefono. */
    static Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(rs.getInt("id"), rs.getString("nombre"), rs.getString("email"),
                rs.getString("password"), rs.getString("direccion"), rs.getString("telefono"));
    }

    private void asignarCampos(PreparedStatement ps, Cliente cliente) throws SQLException {
        ps.setString(1, cliente.getNombre());
        ps.setString(2, cliente.getEmail());
        ps.setString(3, cliente.getPassword());
        JdbcUtils.setStringOpcional(ps, 4, cliente.getDireccion());
        JdbcUtils.setStringOpcional(ps, 5, cliente.getTelefono());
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
