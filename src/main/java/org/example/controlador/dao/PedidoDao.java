package org.example.controlador.dao;

import org.example.model.cliente.Cliente;
import org.example.model.pedido.EstadoPedido;
import org.example.model.pedido.LineaPedido;
import org.example.model.pedido.Pedido;

import java.util.List;
import java.util.Optional;

public interface PedidoDao extends Dao<Pedido> {
    Pedido save(Cliente cliente, Pedido pedido);

    List<Pedido> findByCliente(int clienteId);

    List<Pedido> findByEstado(EstadoPedido estado);

    Optional<Pedido> findPendienteByCliente(int clienteId);

    List<LineaPedido> findLineasByPedido(int pedidoId);

    /** Persiste la línea y, si el pedido todavía no existe en la base de datos, también el pedido. */
    Pedido addLinea(Pedido pedido, LineaPedido linea);

    Pedido addLinea(Cliente cliente, Pedido pedido, LineaPedido linea);
}
