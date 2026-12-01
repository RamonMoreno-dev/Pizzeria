package org.example.controlador;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.controlador.dao.InMemoryProductoDao;
import org.example.model.pedido.Bebida;
import org.example.model.pedido.Pasta;
import org.example.model.pedido.Pizza;
import org.example.model.pedido.Producto;
import org.example.model.pedido.SIZE;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControladorProductoTest {
    private ControladorProducto controlador;
    private Pizza margarita;

    @BeforeEach
    void setUp() {
        controlador = new ControladorProducto(new InMemoryProductoDao());
        margarita = new Pizza(1, "Margarita", 8.50, SIZE.MEDIANA);
        controlador.agregarProducto(margarita);
    }

    @Test
    void buscarPorIdEncuentraElProductoODevuelveVacio() {
        assertSame(margarita, controlador.buscarPorId(1).orElseThrow());
        assertTrue(controlador.buscarPorId(99).isEmpty());
    }

    @Test
    void agregarProductoRechazaNullEIdsDuplicados() {
        assertThrows(IllegalArgumentException.class, () -> controlador.agregarProducto(null));
        assertThrows(IllegalArgumentException.class,
                () -> controlador.agregarProducto(new Bebida(1, "Cola", 2.5)));
        assertEquals(1, controlador.listarProductos().size());
    }

    @Test
    void listarProductosDevuelveUnaCopia() {
        controlador.listarProductos().clear();

        assertEquals(1, controlador.listarProductos().size());
    }

    @Test
    void eliminarProductoSoloEliminaSiExisteYConservaElOrdenDeLosDemas() {
        Pizza primera = new Pizza(2, "Primera", 7.0, SIZE.PEQUENA);
        Pizza ultima = new Pizza(3, "Última", 9.0, SIZE.GRANDE);
        controlador.agregarProducto(primera);
        controlador.agregarProducto(ultima);

        assertTrue(controlador.eliminarProducto(1));
        assertFalse(controlador.eliminarProducto(1));

        List<Producto> restantes = controlador.listarProductos();
        assertEquals(2, restantes.size());
        assertSame(primera, restantes.get(0));
        assertSame(ultima, restantes.get(1));
    }

    @Test
    void actualizarProductoReemplazaPorIdConservandoLaPosicion() {
        Pizza segunda = new Pizza(2, "Segunda", 7.0, SIZE.PEQUENA);
        controlador.agregarProducto(segunda);
        Pizza actualizada = new Pizza(1, "Margarita especial", 10.0, SIZE.GRANDE);

        assertTrue(controlador.actualizarProducto(actualizada));

        assertSame(actualizada, controlador.listarProductos().get(0));
        assertSame(segunda, controlador.listarProductos().get(1));
    }

    @Test
    void actualizarProductoDevuelveFalseSiNoExisteElIdOEsNull() {
        assertFalse(controlador.actualizarProducto(new Pizza(99, "Otra", 5.0, SIZE.PEQUENA)));
        assertFalse(controlador.actualizarProducto(null));
    }

    @Test
    void exportarEImportarConservaLosDatosYAsignaIdsCorrelativos(@TempDir Path dir) throws IOException {
        controlador.agregarProducto(new Bebida(5, "Cola", 2.5));
        controlador.agregarProducto(new Pasta(9, "Carbonara", 11.0, 11.0));
        Path fichero = dir.resolve("productos.json");

        controlador.exportarProductos(fichero);
        ControladorProducto otro = new ControladorProducto(new InMemoryProductoDao());
        otro.importarProductos(fichero);

        List<Producto> importados = otro.listarProductos();
        assertEquals(3, importados.size());
        assertInstanceOf(Pizza.class, importados.get(0));
        assertInstanceOf(Bebida.class, importados.get(1));
        assertInstanceOf(Pasta.class, importados.get(2));
        assertEquals("Carbonara", importados.get(2).getNombre());
        assertEquals(List.of(1, 2, 3), importados.stream().map(Producto::getId).toList());
        assertSame(importados.get(1), otro.buscarPorId(2).orElseThrow());
    }

    @Test
    void importarSustituyeElCatalogoAnterior(@TempDir Path dir) throws IOException {
        Path fichero = dir.resolve("productos.json");
        controlador.exportarProductos(fichero);
        ControladorProducto otro = new ControladorProducto(new InMemoryProductoDao());
        otro.agregarProducto(new Pasta(50, "Lasaña", 12.0, 12.0));

        otro.importarProductos(fichero);

        assertEquals(1, otro.listarProductos().size());
        assertEquals("Margarita", otro.listarProductos().get(0).getNombre());
    }

    @Test
    void elFicheroExportadoNoContieneElIdDelProducto(@TempDir Path dir) throws IOException {
        Path fichero = dir.resolve("productos.json");

        controlador.exportarProductos(fichero);

        JsonNode productos = new ObjectMapper().readTree(Files.readString(fichero));
        assertEquals(1, productos.size());
        assertFalse(productos.get(0).has("id"));
        assertEquals("Pizza", productos.get(0).get("tipo").asText());
    }

    @Test
    void importarDeUnFicheroInexistenteLanzaIOException(@TempDir Path dir) {
        assertThrows(NoSuchFileException.class, () -> controlador.importarProductos(dir.resolve("no-existe.json")));
        assertEquals(1, controlador.listarProductos().size());
    }
}
