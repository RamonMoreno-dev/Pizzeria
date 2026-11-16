package org.example.controlador;

import org.example.model.Cliente;
import org.example.model.Pagable;
import org.example.model.pedido.EstadoPedido;
import org.example.model.pedido.LineaPedido;
import org.example.model.pedido.Pedido;
import org.example.model.pedido.Pizza;
import org.example.model.pedido.SIZE;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControladorPedidoTest {
    private ControladorPedido controlador;
    private Cliente cliente;
    private Pizza producto;

    @BeforeEach
    void setUp() {
        controlador = new ControladorPedido();
        cliente = new Cliente("ramon@example.com", "clave", 1);
        producto = new Pizza(10, "Margarita", 8.50, SIZE.MEDIANO);
    }

    @Test
    void anyadirCarritoCreaPedidoPendienteYLoAsociaAlCliente() {
        Pedido pedido = controlador.anyadirCarrito(cliente, producto, 2);

        assertNotNull(pedido);
        assertEquals(EstadoPedido.PENDIENTE, pedido.getEstado());
        assertEquals(1, pedido.getLineaPedido().size());
        assertEquals(2, pedido.getLineaPedido().get(0).getCantidad());
        assertSame(producto, pedido.getLineaPedido().get(0).getProducto());
        assertSame(pedido, cliente.getPedidos().get(0));
        assertSame(pedido, controlador.listarPedidos().get(0));
    }

    @Test
    void anyadirCarritoDevuelveNullParaArgumentosInvalidos() {
        assertNull(controlador.anyadirCarrito(null, producto, 1));
        assertNull(controlador.anyadirCarrito(cliente, null, 1));
        assertNull(controlador.anyadirCarrito(cliente, producto, 0));
        assertNull(controlador.anyadirCarrito(cliente, producto, -1));
        assertTrue(controlador.listarPedidos().isEmpty());
    }

    @Test
    void agregarProductoAnadeLineaAlPedidoPendiente() {
        Pedido pedido = crearPedido(EstadoPedido.PENDIENTE);

        controlador.agregarProducto(pedido, producto, 3);

        assertEquals(1, pedido.getLineaPedido().size());
        assertEquals(3, pedido.getLineaPedido().get(0).getCantidad());
        assertSame(producto, pedido.getLineaPedido().get(0).getProducto());
    }

    @Test
    void agregarProductoIgnoraArgumentosInvalidosYRechazaPedidoCerrado() {
        Pedido pendiente = crearPedido(EstadoPedido.PENDIENTE);
        controlador.agregarProducto(null, producto, 1);
        controlador.agregarProducto(pendiente, null, 1);
        controlador.agregarProducto(pendiente, producto, 0);
        assertTrue(pendiente.getLineaPedido().isEmpty());

        Pedido finalizado = crearPedido(EstadoPedido.FINALIZADO);
        assertThrows(IllegalStateException.class,
                () -> controlador.agregarProducto(finalizado, producto, 1));
    }

    @Test
    void finalizarPedidoPagaYActualizaEstado() {
        Pedido pedido = crearPedido(EstadoPedido.PENDIENTE);
        pedido.setPrecioTotal(12.5f);
        double[] cantidadPagada = {-1};
        Pagable pagable = cantidad -> {
            cantidadPagada[0] = cantidad;
            return "pagado";
        };

        assertTrue(controlador.finalizarPedido(pedido, pagable));
        assertEquals(12.5, cantidadPagada[0], 0.0001);
        assertEquals(EstadoPedido.FINALIZADO, pedido.getEstado());
    }

    @Test
    void finalizarPedidoDevuelveFalseParaNullOPedidoNoPendiente() {
        assertFalse(controlador.finalizarPedido(null, cantidad -> "pagado"));
        Pedido pendiente = crearPedido(EstadoPedido.PENDIENTE);
        assertFalse(controlador.finalizarPedido(pendiente, null));
        assertEquals(EstadoPedido.PENDIENTE, pendiente.getEstado());

        Pedido entregado = crearPedido(EstadoPedido.ENTREGADO);
        assertFalse(controlador.finalizarPedido(entregado, cantidad -> "pagado"));
        assertEquals(EstadoPedido.ENTREGADO, entregado.getEstado());
    }

    @Test
    void pedidoCanceladoNoSePuedeFinalizarNiCambiaDeEstado() {
        Pedido cancelado = crearPedido(EstadoPedido.PENDIENTE);
        assertTrue(controlador.cancelarPedido(cancelado));

        assertFalse(controlador.finalizarPedido(cancelado, cantidad -> "pagado"));
        assertEquals(EstadoPedido.CANCELADO, cancelado.getEstado());
    }

    @Test
    void entregarPedidoSoloAceptaPedidosFinalizados() {
        Pedido pedido = crearPedido(EstadoPedido.FINALIZADO);

        assertTrue(controlador.entregarPedido(pedido));
        assertEquals(EstadoPedido.ENTREGADO, pedido.getEstado());
        assertFalse(controlador.entregarPedido(pedido));
        assertFalse(controlador.entregarPedido(null));
    }

    @Test
    void cancelarPedidoSoloAceptaPedidosPendientes() {
        Pedido pendiente = crearPedido(EstadoPedido.PENDIENTE);
        assertTrue(controlador.cancelarPedido(pendiente));
        assertEquals(EstadoPedido.CANCELADO, pendiente.getEstado());
        assertFalse(controlador.cancelarPedido(pendiente));
        assertFalse(controlador.cancelarPedido(null));
    }

    @Test
    void listarYObtenerPedidosDevuelvenCopiasYTratanNull() {
        Pedido pedido = controlador.anyadirCarrito(cliente, producto, 1);
        List<Pedido> pedidos = controlador.listarPedidos();
        pedidos.clear();
        assertEquals(1, controlador.listarPedidos().size());

        List<Pedido> delCliente = controlador.obtenerPedidosCliente(cliente);
        delCliente.clear();
        assertEquals(1, cliente.getPedidos().size());
        assertTrue(controlador.obtenerPedidosCliente(null).isEmpty());
        assertSame(pedido, controlador.obtenerPedidosCliente(cliente).get(0));
    }

    @Test
    void buscarPedidoPorIdEncuentraPedidoYDevuelveNullSiNoExiste() {
        Pedido pedido = controlador.anyadirCarrito(cliente, producto, 2);
        pedido.setId(42);

        assertSame(pedido, controlador.buscarPedidoPorId(42));
        assertNull(controlador.buscarPedidoPorId(99));
    }

    @Test
    void calcularPrecioTotalBuscaPedidoYMultiplicaPrecioPorCantidad() {
        Pedido pedido = controlador.anyadirCarrito(cliente, producto, 2);
        pedido.setId(42);
        Pizza bebida = new Pizza(11, "Otra", 2.50, SIZE.PEQUENYO);
        controlador.agregarProducto(pedido, bebida, 4);

        assertEquals(27.0f, controlador.calcularPrecioTotal(42), 0.0001f);
        assertEquals(27.0f, pedido.getPrecioTotal(), 0.0001f);
    }

    @Test
    void calcularPrecioTotalFallaSiNoExisteElPedido() {
        assertThrows(IllegalArgumentException.class,
                () -> controlador.calcularPrecioTotal(99));
    }

    private Pedido crearPedido(EstadoPedido estado) {
        Pedido pedido = new Pedido();
        pedido.setEstadoPedido(estado);
        pedido.setLineaPedido(new ArrayList<LineaPedido>());
        return pedido;
    }
}
