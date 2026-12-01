package org.example.controlador;

import org.example.controlador.dao.PedidoDao;
import org.example.controlador.dao.impl.JdbcPedidoDao;
import org.example.ficheros.GestorGsonPedidos;
import org.example.model.cliente.Cliente;
import org.example.model.cliente.Pagable;
import org.example.model.pedido.EstadoPedido;
import org.example.model.pedido.LineaPedido;
import org.example.model.pedido.Pedido;
import org.example.model.pedido.Producto;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ControladorPedido {
    private final PedidoDao pedidoDao;

    public ControladorPedido() {
        this(JdbcPedidoDao.getInstance());
    }

    public ControladorPedido(PedidoDao pedidoDao) {
        if (pedidoDao == null) {
            throw new IllegalArgumentException("El DAO de pedidos es obligatorio.");
        }
        this.pedidoDao = pedidoDao;
    }

    /** Añade una línea al pedido pendiente del cliente o crea uno nuevo si no tiene. */
    public Pedido anyadirCarrito(Cliente cliente, Producto producto, int cantidad) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente es obligatorio.");
        }
        if (producto == null) {
            throw new IllegalArgumentException("El producto es obligatorio.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que 0.");
        }

        Optional<Pedido> pendiente = buscarPedidoPendiente(cliente);
        if (pendiente.isPresent()) {
            Pedido pedido = pendiente.get();
            int idLinea = pedido.getLineaPedido().size() + 1;
            return pedidoDao.addLinea(pedido, new LineaPedido(idLinea, cantidad, producto));
        }

        Pedido nuevo = new Pedido();
        nuevo.setIdCliente(cliente.getId());
        return pedidoDao.addLinea(cliente, nuevo, new LineaPedido(1, cantidad, producto));
    }

    public Optional<Pedido> buscarPedidoPendiente(Cliente cliente) {
        if (cliente == null) {
            return Optional.empty();
        }
        return pedidoDao.findPendienteByCliente(cliente.getId());
    }

    public boolean finalizarPedido(Cliente cliente, Pagable pagable) {
        if (pagable == null) {
            return false;
        }
        Optional<Pedido> pendiente = buscarPedidoPendiente(cliente);
        if (pendiente.isEmpty()) {
            return false;
        }

        Pedido pedido = pendiente.get();
        pagable.pagar(pedido.getPrecioTotal());
        pedido.setPagable(pagable);
        pedido.setEstadoPedido(EstadoPedido.FINALIZADO);
        return pedidoDao.update(pedido);
    }

    public boolean cancelarPedido(Cliente cliente) {
        Optional<Pedido> pendiente = buscarPedidoPendiente(cliente);
        if (pendiente.isEmpty()) {
            return false;
        }

        Pedido pedido = pendiente.get();
        pedido.setEstadoPedido(EstadoPedido.CANCELADO);
        return pedidoDao.update(pedido);
    }

    public boolean entregarPedido(int idPedido) {
        Optional<Pedido> encontrado = buscarPedidoPorId(idPedido);
        if (encontrado.isEmpty() || encontrado.get().getEstadoPedido() != EstadoPedido.FINALIZADO) {
            return false;
        }

        Pedido pedido = encontrado.get();
        pedido.setEstadoPedido(EstadoPedido.ENTREGADO);
        return pedidoDao.update(pedido);
    }

    public Optional<Pedido> buscarPedidoPorId(int idPedido) {
        return pedidoDao.findById(idPedido);
    }

    public List<Pedido> listarPedidos() {
        return new ArrayList<>(pedidoDao.findAll());
    }

    public List<Pedido> obtenerPedidosCliente(Cliente cliente) {
        if (cliente == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(pedidoDao.findByCliente(cliente.getId()));
    }

    public void exportarPedidos(Path ruta) throws IOException {
        GestorGsonPedidos.exportar(pedidoDao.findAll(), ruta);
    }

    public void importarPedidos(Path ruta) throws IOException {
        List<Pedido> importados = GestorGsonPedidos.importar(ruta);
        for (Pedido actual : pedidoDao.findAll()) {
            pedidoDao.delete(actual.getId());
        }
        for (Pedido nuevo : importados) {
            pedidoDao.save(nuevo);
        }
    }
}
