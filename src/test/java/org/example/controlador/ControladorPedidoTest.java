package org.example.controlador;

import org.example.controlador.dao.InMemoryPedidoDao;
import org.example.model.cliente.Cliente;
import org.example.model.cliente.Pagable;
import org.example.model.pedido.Bebida;
import org.example.model.pedido.EstadoPedido;
import org.example.model.pedido.Pedido;
import org.example.model.pedido.Pizza;
import org.example.model.pedido.SIZE;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControladorPedidoTest {
    private Cliente ana;
    private Cliente bea;
    private Pizza pizza;
    private Bebida bebida;
    private ControladorPedido controlador;

    @BeforeEach
    void setUp() {
        ana = new Cliente("ana@example.com", "clave", 1);
        bea = new Cliente("bea@example.com", "clave", 2);
        pizza = new Pizza(10, "Margarita", 8.50, SIZE.MEDIANA);
        bebida = new Bebida(11, "Cola", 2.50);
        controlador = new ControladorPedido(new InMemoryPedidoDao());
    }

    // --- carrito (pedido pendiente) ---

    @Test
    void sinPedidoPendienteSeCreaUnoNuevoParaElCliente() {
        Pedido pedido = controlador.anyadirCarrito(ana, pizza, 2);

        assertEquals(1, pedido.getId());
        assertEquals(EstadoPedido.PENDIENTE, pedido.getEstadoPedido());
        assertNotNull(pedido.getFecha());
        assertEquals(1, pedido.getLineaPedido().size());
        assertEquals(2, pedido.getLineaPedido().get(0).getCantidad());
        assertSame(pizza, pedido.getLineaPedido().get(0).getProducto());
        assertEquals(17.0, pedido.getPrecioTotal(), 0.0001);
        assertSame(pedido, controlador.obtenerPedidosCliente(ana).get(0));
    }

    @Test
    void conUnPedidoPendienteSeReutilizaElMismoPedido() {
        Pedido primero = controlador.anyadirCarrito(ana, pizza, 2);
        Pedido segundo = controlador.anyadirCarrito(ana, bebida, 4);

        assertSame(primero, segundo);
        assertEquals(1, controlador.listarPedidos().size());
        assertEquals(2, segundo.getLineaPedido().size());
        assertEquals(1, segundo.getLineaPedido().get(0).getId());
        assertEquals(2, segundo.getLineaPedido().get(1).getId());
        assertEquals(27.0, segundo.getPrecioTotal(), 0.0001);
    }

    @Test
    void cadaClienteTieneSuPropioPedidoPendiente() {
        Pedido deAna = controlador.anyadirCarrito(ana, pizza, 1);
        Pedido deBea = controlador.anyadirCarrito(bea, pizza, 1);

        assertNotSame(deAna, deBea);
        assertEquals(2, deBea.getId());
        assertSame(deAna, controlador.buscarPedidoPendiente(ana).orElseThrow());
        assertSame(deBea, controlador.buscarPedidoPendiente(bea).orElseThrow());
        assertTrue(controlador.buscarPedidoPendiente(new Cliente("otro@example.com", "x", 3)).isEmpty());
        assertTrue(controlador.buscarPedidoPendiente(null).isEmpty());
    }

    @Test
    void siElPedidoAnteriorYaNoEstaPendienteSeCreaUnoNuevo() {
        Pedido finalizado = controlador.anyadirCarrito(ana, pizza, 1);
        assertTrue(controlador.finalizarPedido(ana, cantidad -> "pagado"));

        Pedido nuevo = controlador.anyadirCarrito(ana, bebida, 1);

        assertNotSame(finalizado, nuevo);
        assertEquals(EstadoPedido.FINALIZADO, finalizado.getEstadoPedido());
        assertEquals(1, finalizado.getLineaPedido().size());
        assertEquals(EstadoPedido.PENDIENTE, nuevo.getEstadoPedido());
        assertEquals(2, controlador.obtenerPedidosCliente(ana).size());
    }

    @Test
    void tampocoSeReutilizaUnPedidoCancelado() {
        Pedido cancelado = controlador.anyadirCarrito(ana, pizza, 1);
        assertTrue(controlador.cancelarPedido(ana));

        Pedido nuevo = controlador.anyadirCarrito(ana, pizza, 1);

        assertNotSame(cancelado, nuevo);
        assertEquals(EstadoPedido.CANCELADO, cancelado.getEstadoPedido());
    }

    @Test
    void anyadirCarritoRechazaArgumentosInvalidosSinCrearPedidos() {
        assertThrows(IllegalArgumentException.class, () -> controlador.anyadirCarrito(null, pizza, 1));
        assertThrows(IllegalArgumentException.class, () -> controlador.anyadirCarrito(ana, null, 1));
        assertThrows(IllegalArgumentException.class, () -> controlador.anyadirCarrito(ana, pizza, 0));
        assertThrows(IllegalArgumentException.class, () -> controlador.anyadirCarrito(ana, pizza, -1));
        assertTrue(controlador.listarPedidos().isEmpty());
    }

    // --- cambios de estado ---

    @Test
    void finalizarPedidoCobraElTotalDelPedidoPendienteYLoPasaAFinalizado() {
        Pedido pedido = controlador.anyadirCarrito(ana, pizza, 3);
        double[] cobrado = {-1};
        Pagable pagable = cantidad -> {
            cobrado[0] = cantidad;
            return "pagado";
        };

        assertTrue(controlador.finalizarPedido(ana, pagable));

        assertEquals(25.5, cobrado[0], 0.0001);
        assertEquals(EstadoPedido.FINALIZADO, pedido.getEstadoPedido());
        assertSame(pagable, pedido.getPagable());
    }

    @Test
    void finalizarPedidoDevuelveFalseSinCobrarSiNoEsPosible() {
        Pedido pedido = controlador.anyadirCarrito(ana, pizza, 1);
        int[] cobros = {0};
        Pagable pagable = cantidad -> {
            cobros[0]++;
            return "pagado";
        };

        assertFalse(controlador.finalizarPedido(bea, pagable));
        assertFalse(controlador.finalizarPedido(null, pagable));
        assertFalse(controlador.finalizarPedido(ana, null));
        assertEquals(EstadoPedido.PENDIENTE, pedido.getEstadoPedido());

        assertTrue(controlador.finalizarPedido(ana, pagable));
        assertFalse(controlador.finalizarPedido(ana, pagable));
        assertEquals(1, cobros[0]);
    }

    @Test
    void unPedidoCanceladoNoSePuedeFinalizar() {
        Pedido pedido = controlador.anyadirCarrito(ana, pizza, 1);
        assertTrue(controlador.cancelarPedido(ana));

        assertFalse(controlador.finalizarPedido(ana, cantidad -> "pagado"));
        assertEquals(EstadoPedido.CANCELADO, pedido.getEstadoPedido());
    }

    @Test
    void cancelarPedidoCancelaElPedidoPendienteDelCliente() {
        Pedido deAna = controlador.anyadirCarrito(ana, pizza, 1);
        Pedido deBea = controlador.anyadirCarrito(bea, pizza, 1);

        assertTrue(controlador.cancelarPedido(ana));

        assertEquals(EstadoPedido.CANCELADO, deAna.getEstadoPedido());
        assertEquals(EstadoPedido.PENDIENTE, deBea.getEstadoPedido());
    }

    @Test
    void cancelarPedidoDevuelveFalseSiElClienteNoTienePedidoPendiente() {
        assertFalse(controlador.cancelarPedido(ana));
        assertFalse(controlador.cancelarPedido(null));

        controlador.anyadirCarrito(ana, pizza, 1);
        assertTrue(controlador.cancelarPedido(ana));
        assertFalse(controlador.cancelarPedido(ana));
    }

    @Test
    void entregarPedidoSoloAceptaPedidosFinalizados() {
        Pedido pedido = controlador.anyadirCarrito(ana, pizza, 1);

        assertFalse(controlador.entregarPedido(pedido.getId()));
        controlador.finalizarPedido(ana, cantidad -> "pagado");
        assertTrue(controlador.entregarPedido(pedido.getId()));
        assertEquals(EstadoPedido.ENTREGADO, pedido.getEstadoPedido());
        assertFalse(controlador.entregarPedido(pedido.getId()));
        assertFalse(controlador.entregarPedido(99));
    }

    // --- consultas ---

    @Test
    void buscarPedidoPorIdEncuentraElPedidoODevuelveVacio() {
        controlador.anyadirCarrito(ana, pizza, 1);
        Pedido deBea = controlador.anyadirCarrito(bea, pizza, 1);

        assertSame(deBea, controlador.buscarPedidoPorId(deBea.getId()).orElseThrow());
        assertTrue(controlador.buscarPedidoPorId(99).isEmpty());
    }

    @Test
    void listarPedidosDevuelveUnaCopia() {
        controlador.anyadirCarrito(ana, pizza, 1);

        controlador.listarPedidos().clear();

        assertEquals(1, controlador.listarPedidos().size());
    }

    @Test
    void obtenerPedidosClienteDevuelveSoloLosDeEseCliente() {
        Pedido deAna = controlador.anyadirCarrito(ana, pizza, 1);
        controlador.anyadirCarrito(bea, pizza, 1);

        List<Pedido> pedidos = controlador.obtenerPedidosCliente(ana);

        assertEquals(1, pedidos.size());
        assertSame(deAna, pedidos.get(0));
        assertTrue(controlador.obtenerPedidosCliente(new Cliente("otro@example.com", "x", 99)).isEmpty());
        assertTrue(controlador.obtenerPedidosCliente(null).isEmpty());
    }

    // --- Gson a través del controlador ---

    @Test
    void exportarEImportarConservaLosPedidosDeCadaCliente(@TempDir Path dir) throws IOException {
        Pedido original = controlador.anyadirCarrito(ana, pizza, 2);
        controlador.anyadirCarrito(ana, bebida, 4);
        controlador.finalizarPedido(ana, cantidad -> "pagado");
        controlador.anyadirCarrito(bea, bebida, 1);
        Path fichero = dir.resolve("pedidos.json");

        controlador.exportarPedidos(fichero);
        ControladorPedido otro = new ControladorPedido(new InMemoryPedidoDao());
        otro.importarPedidos(fichero);

        assertEquals(2, otro.listarPedidos().size());
        List<Pedido> deAna = otro.obtenerPedidosCliente(ana);
        assertEquals(1, deAna.size());
        Pedido importado = deAna.get(0);
        assertEquals(original.getId(), importado.getId());
        assertEquals(original.getFecha(), importado.getFecha());
        assertEquals(EstadoPedido.FINALIZADO, importado.getEstadoPedido());
        assertEquals(27.0, importado.getPrecioTotal(), 0.0001);
        assertEquals(2, importado.getLineaPedido().size());
        assertEquals(4, importado.getLineaPedido().get(1).getCantidad());
        assertEquals(1, otro.obtenerPedidosCliente(bea).size());
    }

    @Test
    void trasImportarElSiguientePedidoRecibeUnIdNuevo(@TempDir Path dir) throws IOException {
        controlador.anyadirCarrito(ana, pizza, 1);
        controlador.anyadirCarrito(bea, pizza, 1);
        Path fichero = dir.resolve("pedidos.json");
        controlador.exportarPedidos(fichero);

        ControladorPedido otro = new ControladorPedido(new InMemoryPedidoDao());
        otro.importarPedidos(fichero);
        Pedido nuevo = otro.anyadirCarrito(new Cliente("cris@example.com", "x", 3), bebida, 1);

        assertEquals(3, nuevo.getId());
    }

    @Test
    void unPedidoImportadoPendienteSigueSiendoElPedidoPendienteDelCliente(@TempDir Path dir) throws IOException {
        Pedido pendiente = controlador.anyadirCarrito(ana, pizza, 1);
        Path fichero = dir.resolve("pedidos.json");
        controlador.exportarPedidos(fichero);

        ControladorPedido otro = new ControladorPedido(new InMemoryPedidoDao());
        otro.importarPedidos(fichero);

        Pedido importado = otro.buscarPedidoPendiente(ana).orElseThrow();
        assertEquals(pendiente.getId(), importado.getId());
        assertTrue(otro.cancelarPedido(ana));
    }

    @Test
    void importarDeUnFicheroInexistenteLanzaIOException(@TempDir Path dir) {
        assertThrows(NoSuchFileException.class, () -> controlador.importarPedidos(dir.resolve("no-existe.json")));
    }

    @Test
    void listarPedidosDeUnControladorNuevoEstaVacio() {
        assertTrue(controlador.listarPedidos().isEmpty());
    }
}
