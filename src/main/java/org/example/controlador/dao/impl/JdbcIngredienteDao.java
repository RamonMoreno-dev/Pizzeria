package org.example.controlador.dao.impl;



import org.example.controlador.dao.IngredienteDao;
import org.example.databaseConfig.JdbcUtils;
import org.example.databaseConfig.SqlConsumer;
import org.example.databaseConfig.Transaccion;
import org.example.model.pedido.Ingredientes;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class JdbcIngredienteDao implements IngredienteDao {
    private static final String SELECT = "SELECT id, nombre, stock FROM ingrediente";
    private static final String INSERT = "INSERT INTO ingrediente (nombre, stock) VALUES (?, ?)";
    private static final String UPDATE = "UPDATE ingrediente SET nombre = ?, stock = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM ingrediente WHERE id = ?";

    private static final JdbcIngredienteDao INSTANCE = new JdbcIngredienteDao();

    private JdbcIngredienteDao() {
    }

    public static JdbcIngredienteDao getInstance() {
        return INSTANCE;
    }

    @Override
    public Ingredientes save(Ingredientes ingrediente) {
        return Transaccion.ejecutar(conn -> {
            ingrediente.setId(JdbcUtils.insertar(conn, INSERT, ps -> {
                ps.setString(1, ingrediente.getNombre());
                ps.setInt(2, ingrediente.getStock());
            }));
            return ingrediente;
        });
    }

    @Override
    public Optional<Ingredientes> findById(int id) {
        return consultar(SELECT + " WHERE id = ?", ps -> ps.setInt(1, id)).stream().findFirst();
    }

    @Override
    public List<Ingredientes> findAll() {
        return consultar(SELECT + " ORDER BY id", ps -> { });
    }

    @Override
    public boolean update(Ingredientes ingrediente) {
        return Transaccion.ejecutar(conn -> JdbcUtils.actualizar(conn, UPDATE, ps -> {
            ps.setString(1, ingrediente.getNombre());
            ps.setInt(2, ingrediente.getStock());
            ps.setInt(3, ingrediente.getId());
        }) > 0);
    }

    @Override
    public boolean delete(int id) {
        return Transaccion.ejecutar(conn -> JdbcUtils.actualizar(conn, DELETE, ps -> ps.setInt(1, id)) > 0);
    }

    private List<Ingredientes> consultar(String sql, SqlConsumer<PreparedStatement> parametros) {
        return Transaccion.ejecutar(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                parametros.accept(ps);
                return leerIngredientes(ps);
            }
        });
    }

    private List<Ingredientes> leerIngredientes(PreparedStatement ps) throws SQLException {
        List<Ingredientes> ingredientes = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ingredientes.add(new Ingredientes(rs.getInt("id"), rs.getString("nombre"), rs.getInt("stock")));
            }
        }
        return ingredientes;
    }
}
