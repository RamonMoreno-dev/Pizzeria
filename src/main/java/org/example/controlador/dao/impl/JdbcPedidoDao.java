package org.example.controlador.dao.impl;

import org.example.controlador.dao.DaoException;
import org.example.controlador.dao.PedidoDao;


import org.example.databaseConfig.JdbcUtils;
import org.example.databaseConfig.SqlConsumer;
import org.example.databaseConfig.Transaccion;
import org.example.model.MetodoPago;
import org.example.model.cliente.Cliente;
import org.example.model.cliente.Pagable;
import org.example.model.cliente.PagarEfectivo;
import org.example.model.cliente.PagarTarjeta;
import org.example.model.pedido.*;


import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Lee el pedido con su cliente y sus líneas (y de cada línea su producto con ingredientes).
 * No hay referencias circulares: Pedido -> Cliente, Pedido -> LineaPedido -> Producto.
 */
public final class JdbcPedidoDao implements PedidoDao {
    private static final String SELECT = """
            SELECT p.id AS pedido_id, p.fecha, p.precioTotal, p.estado, p.metodo_pago,
                   c.id, c.nombre, c.email, c.password, c.direccion, c.telefono
            FROM pedido p JOIN cliente c ON c.id = p.cliente_id
            """;
    private static final String INSERT_PEDIDO = """
            INSERT INTO pedido (id, cliente_id, fecha, precioTotal, estado, metodo_pago)
            VALUES (NULL, ?, ?, ?, ?, ?)
            """;
    private static final String INSERT_LINEA =
            "INSERT INTO linea_pedido (pedido_id, producto_id, cantidad) VALUES (?, ?, ?)";
    private static final String SELECT_LINEAS =
            "SELECT id, producto_id, cantidad FROM linea_pedido WHERE pedido_id = ? ORDER BY id";
    private static final String UPDATE =
            "UPDATE pedido SET fecha = ?, precioTotal = ?, estado = ?, metodo_pago = ? WHERE id = ?";
    private static final String UPDATE_TOTAL = "UPDATE pedido SET precioTotal = ? WHERE id = ?";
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
        if (pedido == null || pedido.getIdCliente() <= 0) {
            throw new IllegalArgumentException("Para guardar un pedido nuevo, indica también el cliente.");
        }
        return Transaccion.ejecutar(conn -> {
            recalcularSiTieneProductos(pedido);
            insertarPedido(conn, pedido.getIdCliente(), pedido);
            for (LineaPedido linea : pedido.getLineaPedido()) {
                if (linea.getProducto() != null) {
                    insertarLinea(conn, pedido.getId(), linea);
                }
            }
            return pedido;
        });
    }

    @Override
    public Pedido save(Cliente cliente, Pedido pedido) {
        if (cliente == null || pedido == null) {
            throw new IllegalArgumentException("El cliente y el pedido no pueden ser null.");
        }
        return Transaccion.ejecutar(conn -> {
            recalcularSiTieneProductos(pedido);
            insertarPedido(conn, cliente.getId(), pedido);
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
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido no puede ser null.");
        }
        return Transaccion.ejecutar(conn -> JdbcUtils.actualizar(conn, UPDATE, ps -> {
            ps.setDate(1, pedido.getFecha());
            ps.setDouble(2, pedido.getPrecioTotal());
            ps.setString(3, pedido.getEstado().name());
            asignarMetodoPago(ps, 4, pedido.getPagable());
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
        List<Pedido> pendientes = consultar(SELECT + " WHERE c.id = ? AND p.estado = ?", ps -> {
            ps.setInt(1, clienteId);
            ps.setString(2, EstadoPedido.PENDIENTE.name());
        });
        if (pendientes.size() > 1) {
            throw new DaoException("El cliente " + clienteId + " tiene más de un pedido pendiente.");
        }
        return pendientes.stream().findFirst();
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
        if (pedido == null || pedido.getId() == 0) {
            throw new IllegalArgumentException("Para crear el pedido, indica también el cliente.");
        }
        return Transaccion.ejecutar(conn -> {
            double total = pedido.getPrecioTotal() + calcularImporte(linea);
            insertarLinea(conn, pedido.getId(), linea);
            actualizarPrecioTotal(conn, pedido.getId(), total);
            pedido.agregarLinea(linea);
            return pedido;
        });
    }

    @Override
    public Pedido addLinea(Cliente cliente, Pedido pedido, LineaPedido linea) {
        if (cliente == null || pedido == null) {
            throw new IllegalArgumentException("El cliente y el pedido no pueden ser null.");
        }
        return Transaccion.ejecutar(conn -> {
            if (pedido.getId() == 0) {
                recalcularSiTieneProductos(pedido);
                insertarPedido(conn, cliente.getId(), pedido);
                for (LineaPedido lineaExistente : pedido.getLineaPedido()) {
                    insertarLinea(conn, pedido.getId(), lineaExistente);
                }
            }
            double total = pedido.getPrecioTotal() + calcularImporte(linea);
            insertarLinea(conn, pedido.getId(), linea);
            actualizarPrecioTotal(conn, pedido.getId(), total);
            pedido.agregarLinea(linea);
            return pedido;
        });
    }

    // ---------- Escritura interna ----------

    private void recalcularSiTieneProductos(Pedido pedido) {
        boolean todasConProducto = pedido.getLineaPedido().stream().allMatch(l -> l.getProducto() != null);
        if (todasConProducto && !pedido.getLineaPedido().isEmpty()) {
            pedido.calcularPrecioTotal();
        }
    }

    private void insertarPedido(Connection conn, int clienteId, Pedido pedido) throws SQLException {
        pedido.setIdCliente(clienteId);
        pedido.setId(JdbcUtils.insertar(conn, INSERT_PEDIDO, ps -> {
            ps.setInt(1, clienteId);
            ps.setDate(2, pedido.getFecha());
            ps.setFloat(3, pedido.getPrecioTotal());
            ps.setString(4, pedido.getEstado().name());
            asignarMetodoPago(ps, 5, pedido.getPagable());
        }));
    }

    private void insertarLinea(Connection conn, int pedidoId, LineaPedido linea) throws SQLException {
        linea.setId(JdbcUtils.insertar(conn, INSERT_LINEA, ps -> {
            ps.setInt(1, pedidoId);
            ps.setInt(2, linea.getProducto().getId());
            ps.setInt(3, linea.getCantidad());
        }));
    }

    private double calcularImporte(LineaPedido linea) {
        if (linea == null || linea.getProducto() == null || linea.getCantidad() <= 0) {
            throw new IllegalArgumentException("La línea debe tener producto y cantidad positiva.");
        }
        return linea.getProducto().getPrecio() * linea.getCantidad();
    }

    private void actualizarPrecioTotal(Connection conn, int pedidoId, double total) throws SQLException {
        JdbcUtils.actualizar(conn, UPDATE_TOTAL, ps -> {
            ps.setDouble(1, total);
            ps.setInt(2, pedidoId);
        });
    }

    private void asignarMetodoPago(PreparedStatement ps, int indice, Pagable metodoPago) throws SQLException {
        if (metodoPago == null) {
            ps.setNull(indice, Types.VARCHAR);
        } else if (metodoPago instanceof MetodoPago tipo) {
            ps.setString(indice, tipo.name());
        } else if (metodoPago instanceof PagarEfectivo) {
            ps.setString(indice, MetodoPago.EFECTIVO.name());
        } else if (metodoPago instanceof PagarTarjeta) {
            ps.setString(indice, MetodoPago.TARJETA.name());
        } else {
            throw new IllegalArgumentException("El método de pago no se puede guardar en la base de datos.");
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
        pedidos.forEach(pedido -> {
            float totalGuardado = pedido.getPrecioTotal();
            pedido.setLineaPedido(findLineasByPedido(pedido.getId()));
            pedido.setPrecioTotal(totalGuardado);
        });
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
        Pedido pedido = new Pedido();
        pedido.setId(rs.getInt("pedido_id"));
        pedido.setIdCliente(rs.getInt("id"));
        pedido.setFecha(rs.getDate("fecha"));
        pedido.setPrecioTotal(rs.getFloat("precioTotal"));
        pedido.setEstado(EstadoPedido.valueOf(rs.getString("estado")));
        String metodoPago = rs.getString("metodo_pago");
        if (metodoPago != null) {
            pedido.setPagable(MetodoPago.valueOf(metodoPago));
        }
        return pedido;
    }

    private List<LineaPedido> leerLineas(PreparedStatement ps) throws SQLException {
        List<LineaPedido> lineas = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Producto producto = buscarProducto(rs.getInt("producto_id"));
                lineas.add(new LineaPedido(rs.getInt("id"), rs.getInt("cantidad"), producto));
            }
        }
        return lineas;
    }

    private Producto buscarProducto(int productoId) {
        return JdbcProductoDao.getInstance().findById(productoId)
                .orElseThrow(() -> new DaoException("No existe el producto " + productoId));
    }
}
