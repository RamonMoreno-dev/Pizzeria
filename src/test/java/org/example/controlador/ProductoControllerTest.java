package org.example.controlador;

import org.example.model.pedido.Pizza;
import org.example.model.pedido.Producto;
import org.example.model.pedido.SIZE;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductoControllerTest {
    private ProductoController controlador;
    private Pizza pizza;

    @BeforeEach
    void setUp() {
        controlador = new ProductoController();
        pizza = new Pizza(1, "Margarita", 8.50, SIZE.MEDIANO);
        controlador.agregarProducto(pizza);
    }

    @Test
    void buscarPorIdEncuentraProductoYDevuelveNullSiNoExiste() {
        assertSame(pizza, controlador.buscarPorId(1));
        assertNull(controlador.buscarPorId(99));
    }

    @Test
    void listarProductosDevuelveCopiaDeLaLista() {
        List<Producto> resultado = controlador.listarProductos();
        resultado.clear();

        assertEquals(1, controlador.listarProductos().size());
    }

    @Test
    void eliminarProductoSoloEliminaSiExiste() {
        assertTrue(controlador.eliminarProducto(1));
        assertTrue(controlador.listarProductos().isEmpty());
        assertFalse(controlador.eliminarProducto(1));
    }

    @Test
    void eliminarProductoConservaLosDemasYElOrden() {
        Pizza primero = new Pizza(2, "Primera", 7.0, SIZE.PEQUENYO);
        Pizza ultimo = new Pizza(3, "Última", 9.0, SIZE.GRANDE);
        controlador.agregarProducto(primero);
        controlador.agregarProducto(ultimo);

        assertTrue(controlador.eliminarProducto(1));

        assertEquals(2, controlador.listarProductos().size());
        assertSame(primero, controlador.listarProductos().get(0));
        assertSame(ultimo, controlador.listarProductos().get(1));
    }

    @Test
    void agregarProductoRechazaNull() {
        assertThrows(IllegalArgumentException.class, () -> controlador.agregarProducto(null));
        assertEquals(1, controlador.listarProductos().size());
    }

    @Test
    void actualizarProductoReemplazaProductoConElMismoId() {
        Pizza actualizada = new Pizza(1, "Margarita especial", 10.0, SIZE.GRANDE);
        List<Producto> productos = new ArrayList<>(List.of(pizza));

        assertTrue(ProductoController.actualizarProducto(actualizada, productos));
        assertEquals(1, productos.size());
        assertSame(actualizada, productos.get(0));
    }

    @Test
    void actualizarProductoConservaLaPosicionYNoModificaLosDemas() {
        Pizza primero = new Pizza(2, "Primera", 7.0, SIZE.PEQUENYO);
        Pizza original = new Pizza(1, "Margarita", 8.50, SIZE.MEDIANO);
        Pizza ultimo = new Pizza(3, "Última", 9.0, SIZE.GRANDE);
        List<Producto> productos = new ArrayList<>(List.of(primero, original, ultimo));
        Pizza actualizada = new Pizza(1, "Margarita especial", 10.0, SIZE.GRANDE);

        assertTrue(ProductoController.actualizarProducto(actualizada, productos));

        assertEquals(3, productos.size());
        assertSame(primero, productos.get(0));
        assertSame(actualizada, productos.get(1));
        assertSame(ultimo, productos.get(2));
    }

    @Test
    void actualizarProductoDevuelveFalseSiNoExisteIdONull() {
        List<Producto> productos = new ArrayList<>(List.of(pizza));

        assertFalse(ProductoController.actualizarProducto(
                new Pizza(99, "Otra", 5.0, SIZE.PEQUENYO), productos));
        assertFalse(ProductoController.actualizarProducto(null, productos));
        assertFalse(ProductoController.actualizarProducto(pizza, null));
        assertEquals(1, productos.size());
    }
}
