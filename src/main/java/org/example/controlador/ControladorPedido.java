package org.example.controlador;

import org.example.model.Cliente;
import org.example.model.pedido.EstadoPedido;
import org.example.model.Pagable;
import org.example.model.pedido.Producto;
import org.example.model.pedido.LineaPedido;
import org.example.model.pedido.Pedido;

import java.util.ArrayList;
import java.util.List;

public class ControladorPedido {

    private final List<Pedido> pedidos = new ArrayList<>();


    public Pedido anyadirCarrito(Cliente cliente, Producto producto, int cantidad) {

        if (cliente == null || producto == null || cantidad <= 0) {
            return null;
        }

        Pedido pedido = new Pedido();

        if (cliente.getPedidos() == null) {
            cliente.setPedidos(new ArrayList<>());
        }
        pedido.setLineaPedido(new ArrayList<>());
        cliente.getPedidos().add(pedido);

        LineaPedido linea = new LineaPedido(producto, cantidad);
        pedido.agregarLinea(linea);

        // Al añadir el primer producto pasa a PENDIENTE
        pedido.setEstadoPedido(EstadoPedido.PENDIENTE);

        pedidos.add(pedido);

        return pedido;
    }

    public void agregarProducto(Pedido pedido,
                                Producto producto,
                                int cantidad) {

        if (pedido == null || producto == null || cantidad <= 0) {
            return;
        }

        if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
            throw new IllegalStateException(
                    "No se pueden añadir productos a este pedido."
            );
        }

        LineaPedido linea = new LineaPedido(producto, cantidad);
        pedido.agregarLinea(linea);
    }

    public boolean finalizarPedido(Pedido pedido, Pagable pagable) {

        if (pedido == null || pagable == null) {
            return false;
        }

        if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
            return false;
        }

        System.out.println(pagable.pagar(pedido.getPrecioTotal()));

        pedido.setEstado(EstadoPedido.FINALIZADO);

        return true;
    }

    public boolean entregarPedido(Pedido pedido) {

        if (pedido == null) {
            return false;
        }

        if (pedido.getEstado() != EstadoPedido.FINALIZADO) {
            return false;
        }

        pedido.setEstado(EstadoPedido.ENTREGADO);

        return true;
    }

    public boolean cancelarPedido(Pedido pedido) {

        if (pedido == null) {
            return false;
        }

        // Solo se pueden cancelar pedidos pendientes
        if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
            return false;
        }

        pedido.setEstado(EstadoPedido.CANCELADO);

        return true;
    }

    public List<Pedido> listarPedidos() {
        return new ArrayList<>(pedidos);
    }

    public Pedido buscarPedidoPorId(int id) {
        for (Pedido pedido : pedidos) {
            if (pedido.getId() == id) {
                return pedido;
            }
        }
        return null;
    }

    public float calcularPrecioTotal(int idPedido) {
        Pedido pedido = buscarPedidoPorId(idPedido);
        if (pedido == null) {
            throw new IllegalArgumentException("No existe un pedido con id " + idPedido);
        }

        pedido.calcularPrecioTotal();
        return pedido.getPrecioTotal();
    }

    public List<Pedido> obtenerPedidosCliente(Cliente cliente) {
        if (cliente == null || pedidos == null) {
            return new ArrayList<>();
        }

        if (cliente.getPedidos() == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(cliente.getPedidos());
    }
}
