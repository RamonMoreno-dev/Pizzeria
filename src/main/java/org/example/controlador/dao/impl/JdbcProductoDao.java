package org.example.controlador.dao.impl;



import org.example.controlador.dao.DaoException;
import org.example.controlador.dao.ProductoDao;
import org.example.databaseConfig.JdbcUtils;
import org.example.databaseConfig.SqlConsumer;
import org.example.databaseConfig.Transaccion;
import org.example.model.pedido.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;



/**
 * Herencia Joined: tabla producto (común) + tablas pizza, bebida y pasta con el mismo id (PK y FK a producto).
 * Al leer, el producto, su subtipo, sus ingredientes y su config se recuperan en una sola query.
 */
public final class JdbcProductoDao implements ProductoDao {
    private static final String SELECT = """
            SELECT p.id, p.nombre, p.precio,
                   pz.id AS pizza_id, pz.es_vegano,
                   b.id AS bebida_id,
                   pa.id AS pasta_id, pa.es_vegano AS pasta_es_vegano,
                   i.id AS ing_id, i.nombre AS ing_nombre, i.stock AS ing_stock,
                   c.size AS cfg_size, c.precio AS cfg_precio
            FROM producto p
            LEFT JOIN pizza pz ON pz.id = p.id
            LEFT JOIN bebida b ON b.id = p.id
            LEFT JOIN pasta pa ON pa.id = p.id
            LEFT JOIN producto_ingrediente rel ON rel.producto_id = p.id
            LEFT JOIN ingrediente i ON i.id = rel.ingrediente_id
            LEFT JOIN producto_config c ON c.producto_id = p.id
            """;
    private static final String INSERT_PRODUCTO = "INSERT INTO producto (nombre, precio) VALUES (?, ?)";
    private static final String INSERT_PIZZA = "INSERT INTO pizza (id, es_vegano) VALUES (?, ?)";
    private static final String INSERT_BEBIDA = "INSERT INTO bebida (id) VALUES (?)";
    private static final String INSERT_PASTA = "INSERT INTO pasta (id, es_vegano) VALUES (?, ?)";
    private static final String INSERT_INGREDIENTE =
            "INSERT INTO producto_ingrediente (producto_id, ingrediente_id) VALUES (?, ?)";
    private static final String INSERT_CONFIG =
            "INSERT INTO producto_config (producto_id, size, precio) VALUES (?, ?, ?)";
    private static final String UPDATE_PRODUCTO = "UPDATE producto SET nombre = ?, precio = ? WHERE id = ?";
    private static final String UPDATE_PIZZA = "UPDATE pizza SET es_vegano = ? WHERE id = ?";
    private static final String UPDATE_PASTA = "UPDATE pasta SET es_vegano = ? WHERE id = ?";
    private static final String DELETE_INGREDIENTES = "DELETE FROM producto_ingrediente WHERE producto_id = ?";
    private static final String DELETE_CONFIG = "DELETE FROM producto_config WHERE producto_id = ?";
    private static final String DELETE_PRODUCTO = "DELETE FROM producto WHERE id = ?";
    private static final String SELECT_INGREDIENTES = """
        SELECT i.id, i.nombre, i.stock FROM ingrediente i
        JOIN producto_ingrediente rel ON rel.ingrediente_id = i.id
        WHERE rel.producto_id = ? ORDER BY i.id
        """;

    private static final JdbcProductoDao INSTANCE = new JdbcProductoDao();

    private JdbcProductoDao() {
    }

    public static JdbcProductoDao getInstance() {
        return INSTANCE;
    }

    // ---------- CRUD ----------

    @Override
    public Producto save(Producto producto) {
        return Transaccion.ejecutar(conn -> {
            producto.setId(JdbcUtils.insertar(conn, INSERT_PRODUCTO, ps -> asignarBase(ps, producto)));
            insertarSubtipo(conn, producto);
            insertarIngredientes(conn, producto);
            insertarConfig(conn, producto);
            return producto;
        });
    }

    @Override
    public Optional<Producto> findById(int id) {
        return consultar(SELECT + " WHERE p.id = ? ORDER BY p.id", ps -> ps.setInt(1, id)).stream().findFirst();
    }

    @Override
    public List<Producto> findAll() {
        return consultar(SELECT + " ORDER BY p.id", ps -> { });
    }

    @Override
    public boolean update(Producto producto) {
        return Transaccion.ejecutar(conn -> {
            boolean existe = JdbcUtils.actualizar(conn, UPDATE_PRODUCTO, ps -> {
                asignarBase(ps, producto);
                ps.setInt(3, producto.getId());
            }) > 0;
            if (existe) {
                actualizarRelaciones(conn, producto);
            }
            return existe;
        });
    }

    @Override
    public boolean delete(int id) {
        return Transaccion.ejecutar(conn -> JdbcUtils.actualizar(conn, DELETE_PRODUCTO, ps -> ps.setInt(1, id)) > 0);
    }

    @Override
    public List<Ingredientes> findIngredientesByProducto(int productoId) {
        return Transaccion.ejecutar(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(SELECT_INGREDIENTES)) {
                ps.setInt(1, productoId);
                return leerIngredientes(ps);
            }
        });
    }

    // ---------- Escritura ----------

    private void asignarBase(PreparedStatement ps, Producto producto) throws SQLException {
        ps.setString(1, producto.getNombre());
        ps.setDouble(2, producto.getPrecio());
    }

    private void insertarSubtipo(Connection conn, Producto producto) throws SQLException {
        if (producto instanceof Pizza pizza) {
            JdbcUtils.actualizar(conn, INSERT_PIZZA, ps -> {
                ps.setInt(1, pizza.getId());
                JdbcUtils.setBooleanOpcional(ps, 2, pizza.isEsVegano());
            });
        } else if (producto instanceof Pasta pasta) {
            JdbcUtils.actualizar(conn, INSERT_PASTA, ps -> {
                ps.setInt(1, pasta.getId());
                JdbcUtils.setBooleanOpcional(ps, 2, pasta.isEsVegano());
            });
        } else if (producto instanceof Bebida) {
            JdbcUtils.actualizar(conn, INSERT_BEBIDA, ps -> ps.setInt(1, producto.getId()));
        } else {
            throw new DaoException("Subtipo de producto no soportado: " + producto.getClass().getSimpleName());
        }
    }
    private void insertarConfig(Connection conn, Producto producto) throws SQLException {
        if (producto.getConfig().isEmpty()) {
            return; // pasta: no tiene config
        }
        try (PreparedStatement ps = conn.prepareStatement(INSERT_CONFIG)) {
            for (Map.Entry<SIZE, Double> entrada : producto.getConfig().entrySet()) {
                ps.setInt(1, producto.getId());
                ps.setString(2, entrada.getKey().name());
                ps.setDouble(3, entrada.getValue());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void insertarIngredientes(Connection conn, Producto producto) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(INSERT_INGREDIENTE)) {
            for (Ingredientes ingrediente : producto.getIngredientes()) {
                ps.setInt(1, producto.getId());
                ps.setInt(2, ingrediente.getId());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void actualizarRelaciones(Connection conn, Producto producto) throws SQLException {
        if (producto instanceof Pizza pizza) {
            JdbcUtils.actualizar(conn, UPDATE_PIZZA, ps -> {
                JdbcUtils.setBooleanOpcional(ps, 1, pizza.isEsVegano());
                ps.setInt(2, pizza.getId());
            });
        } else if (producto instanceof Pasta pasta) {
            JdbcUtils.actualizar(conn, UPDATE_PASTA, ps -> {
                JdbcUtils.setBooleanOpcional(ps, 1, pasta.isEsVegano());
                ps.setInt(2, pasta.getId());
            });
        }
        JdbcUtils.actualizar(conn, DELETE_INGREDIENTES, ps -> ps.setInt(1, producto.getId()));
        JdbcUtils.actualizar(conn, DELETE_CONFIG, ps -> ps.setInt(1, producto.getId()));
        insertarIngredientes(conn, producto);
        insertarConfig(conn, producto);
    }





    // ---------- Lectura ----------

    private List<Producto> consultar(String sql, SqlConsumer<PreparedStatement> parametros) {
        return Transaccion.ejecutar(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                parametros.accept(ps);
                try (ResultSet rs = ps.executeQuery()) {
                    return agrupar(rs);
                }
            }
        });
    }
    private void agregarIngrediente(ResultSet rs, Producto producto) throws SQLException {
        int ingId = rs.getInt("ing_id");
        if (rs.wasNull()) {
            return; // bebida: la fila trae NULL
        }
        if (producto.getIngredientes().stream().noneMatch(i -> i.getId() == ingId)) {
            producto.getIngredientes().add(new Ingredientes(ingId, rs.getString("ing_nombre"),rs.getInt("ing_stock")));
        }
    }

    /** La query devuelve una fila por combinación ingrediente/config: se agrupan por producto. */
    private List<Producto> agrupar(ResultSet rs) throws SQLException {
        Map<Integer, Producto> productos = new LinkedHashMap<>();
        while (rs.next()) {
            int id = rs.getInt("id");
            Producto producto = productos.get(id);
            if (producto == null) {
                producto = crearProducto(rs);
                productos.put(id, producto);
            }
            agregarIngrediente(rs, producto);
            agregarConfig(rs, producto);
        }
        return new ArrayList<>(productos.values());
    }

    private Producto crearProducto(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nombre = rs.getString("nombre");
        double precio = rs.getDouble("precio");
        rs.getInt("pizza_id");
        if (!rs.wasNull()) {
            Pizza pizza = new Pizza(id, nombre, precio);
            pizza.setEsVegano(Boolean.TRUE.equals(JdbcUtils.getBooleanOpcional(rs, "es_vegano")));
            return pizza;
        }
        rs.getInt("bebida_id");
        if (!rs.wasNull()) {
            return new Bebida(id, nombre, precio);
        }
        rs.getInt("pasta_id");
        if (!rs.wasNull()) {
            Pasta pasta = new Pasta(id, nombre, precio, precio);
            pasta.setEsVegano(Boolean.TRUE.equals(JdbcUtils.getBooleanOpcional(rs, "pasta_es_vegano")));
            return pasta;
        }
        throw new DaoException("El producto " + id + " no es pizza, bebida ni pasta");
    }

    private void agregarConfig(ResultSet rs, Producto producto) throws SQLException {
        String size = rs.getString("cfg_size");
        if (size != null) {
            SIZE tam = SIZE.valueOf(size);
            double precio = rs.getDouble("cfg_precio");
            if (producto instanceof Bebida bebida) {
                bebida.getConfig().put(tam, precio);
            } else {
                producto.setConfig(tam, precio);
            }
        }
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
