package org.example.controlador.dao.impl;

import org.example.controlador.dao.PedidoDao;

import org.example.databaseConfig;
import org.example.databaseConfig;
import org.example.databaseConfig.JdbcUtils;
import org.example.databaseConfig.SqlConsumer;
import org.example.databaseConfig.Transaccion;
import org.example.model.pedido.EstadoPedido;
import org.example.model.pedido.LineaPedido;
import org.example.model.pedido.Pedido;
import org.example.model.pedido.Producto;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Lee el pedido con su cliente y sus líneas (y de cada línea su producto con ingredientes).
 * No hay referencias circulares: Pedido -> Cliente, Pedido -> LineaPedido -> Producto.
 */
public final class JdbcPedidoDao implements PedidoDao {
    private static final String SELECT = """
            SELECT p.id AS pedido_id, p.fecha, p.estado, p.metodo_pago,
                   c.id, c.nombre, c.email, c.password, c.direccion, c.telefono
            FROM pedido p JOIN cliente c ON c.id = p.cliente_id
            """;
    // El estado no se inserta: toma el valor DEFAULT 'PENDIENTE' definido en SQL.
    private static final String INSERT_PEDIDO = "INSERT INTO pedido (cliente_id, fecha) VALUES (?, ?)";
    private static final String SELECT_ESTADO = "SELECT estado FROM pedido WHERE id = ?";
    private static final String INSERT_LINEA =
            "INSERT INTO linea_pedido (pedido_id, producto_id, cantidad, size) VALUES (?, ?, ?, ?)";
    private static final String SELECT_LINEAS =
            "SELECT id, producto_id, cantidad, size FROM linea_pedido WHERE pedido_id = ? ORDER BY id";
    private static final String UPDATE =
            "UPDATE pedido SET cliente_id = ?, fecha = ?, estado = ?, metodo_pago = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM pedido WHERE id = ?";

    private static final JdbcPedidoDao INSTANCE = new JdbcPedidoDao();

    private JdbcPedidoDao() {
    }

    public static JdbcPedidoDao getInstance() {
        return INSTANCE;
    }

    // ---------- CRUD ----------

    @Override
    public Pedido save(Pedido pedido) {
        return Transaccion.ejecutar(conn -> {
            insertarPedido(conn, pedido);
            for (LineaPedido linea : pedido.getLineaPedido()) {
                insertarLinea(conn, pedido.getId(), linea);
            }
            return pedido;
        });
    }

    @Override
    public Optional<Pedido> findById(int id) {
        return consultar(SELECT + " WHERE p.id = ?", ps -> ps.setInt(1, id)).stream().findFirst();
    }

    @Override
    public List<Pedido> findAll() {
        return consultar(SELECT + " ORDER BY p.id", ps -> { });
    }

    @Override
    public boolean update(Pedido pedido) {
        return Transaccion.ejecutar(conn -> JdbcUtils.actualizar(conn, UPDATE, ps -> {

            ps.setDate(1, pedido.getFecha());
            ps.setString(2, pedido.getEstado().name());
            asignarMetodoPago(ps, pedido.getMetodoPago());
            ps.setInt(5, pedido.getId());
        }) > 0);
    }

    @Override
    public boolean delete(int id) {
        return Transaccion.ejecutar(conn -> JdbcUtils.actualizar(conn, DELETE, ps -> ps.setInt(1, id)) > 0);
    }

    // ---------- Operaciones específicas ----------

    @Override
    public List<Pedido> findByCliente(int clienteId) {
        return consultar(SELECT + " WHERE c.id = ? ORDER BY p.id", ps -> ps.setInt(1, clienteId));
    }

    @Override
    public List<Pedido> findByEstado(EstadoPedido estado) {
        return consultar(SELECT + " WHERE p.estado = ? ORDER BY p.id", ps -> ps.setString(1, estado.name()));
    }

    @Override
    public Optional<Pedido> findPendienteByCliente(int clienteId) {
        return consultar(SELECT + " WHERE c.id = ? AND p.estado = ?", ps -> {
            ps.setInt(1, clienteId);
            ps.setString(2, EstadoPedido.PENDIENTE.name());
        }).stream().findFirst();
    }

    @Override
    public List<LineaPedido> findLineasByPedido(int pedidoId) {
        return Transaccion.ejecutar(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(SELECT_LINEAS)) {
                ps.setInt(1, pedidoId);
                return leerLineas(ps);
            }
        });
    }

    @Override
    public Pedido addLinea(Pedido pedido, LineaPedido linea) {
        return Transaccion.ejecutar(conn -> {
            if (pedido.getId() == 0) {
                insertarPedido(conn, pedido);
            }
            insertarLinea(conn, pedido.getId(), linea);
            pedido.agregarLinea(linea);
            return pedido;
        });
    }

    // ---------- Escritura interna ----------

    private void insertarPedido(Connection conn, Pedido pedido) throws SQLException {
        pedido.setId(JdbcUtils.insertar(conn, INSERT_PEDIDO, ps -> {
            ps.setInt(1, pedido.getCliente().getId());
            ps.setTimestamp(2, Timestamp.valueOf(pedido.getFecha()));
        }));
        pedido.setEstado(leerEstado(conn, pedido.getId()));
    }

    private EstadoPedido leerEstado(Connection conn, int pedidoId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SELECT_ESTADO)) {
            ps.setInt(1, pedidoId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return EstadoPedido.valueOf(rs.getString("estado"));
                }
                throw new SQLException("No se encontró el pedido " + pedidoId);
            }
        }
    }

    private void insertarLinea(Connection conn, int pedidoId, LineaPedido linea) throws SQLException {
        linea.setId(JdbcUtils.insertar(conn, INSERT_LINEA, ps -> {
            ps.setInt(1, pedidoId);
            ps.setInt(2, linea.getProducto().getId());
            ps.setInt(3, linea.getCantidad());
            ps.setString(4, linea.getSize().name());
        }));
    }

    private void asignarMetodoPago(PreparedStatement ps, MetodoPago metodoPago) throws SQLException {
        if (metodoPago == null) {
            ps.setNull(4, Types.VARCHAR);
        } else {
            ps.setString(4, metodoPago.name());
        }
    }

    // ---------- Lectura interna ----------

    private List<Pedido> consultar(String sql, SqlConsumer<PreparedStatement> parametros) {
        List<Pedido> pedidos = Transaccion.ejecutar(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                parametros.accept(ps);
                return leerPedidos(ps);
            }
        });
        pedidos.forEach(pedido -> pedido.setLineas(findLineasByPedido(pedido.getId())));
        return pedidos;
    }

    private List<Pedido> leerPedidos(PreparedStatement ps) throws SQLException {
        List<Pedido> pedidos = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                pedidos.add(mapearPedido(rs));
            }
        }
        return pedidos;
    }

    private Pedido mapearPedido(ResultSet rs) throws SQLException {
        Pedido pedido = new Pedido(JdbcClienteDao.mapear(rs));
        pedido.setId(rs.getInt("pedido_id"));
        pedido.setFecha(rs.getTimestamp("fecha").toLocalDateTime());
        pedido.setEstado(EstadoPedido.valueOf(rs.getString("estado")));
        String metodoPago = rs.getString("metodo_pago");
        if (metodoPago != null) {
            pedido.setMetodoPago(MetodoPago.valueOf(metodoPago));
        }
        return pedido;
    }

    private List<LineaPedido> leerLineas(PreparedStatement ps) throws SQLException {
        List<LineaPedido> lineas = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Producto producto = buscarProducto(rs.getInt("producto_id"));
                lineas.add(new LineaPedido(rs.getInt("id"), producto, rs.getInt("cantidad"),
                        Size.valueOf(rs.getString("size"))));
            }
        }
        return lineas;
    }

    private Producto buscarProducto(int productoId) {
        return JdbcProductoDao.getInstance().findById(productoId)
                .orElseThrow(() -> new DaoException("No existe el producto " + productoId));
    }
}
