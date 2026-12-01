package org.example.controlador;

import org.example.controlador.dao.InMemoryIngredienteDao;
import org.example.model.pedido.Ingredientes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControladorIngredienteTest {
    private ControladorIngrediente controlador;
    private Ingredientes tomate;

    @BeforeEach
    void setUp() {
        controlador = new ControladorIngrediente(new InMemoryIngredienteDao());
        tomate = new Ingredientes(1, "Tomate", 20);
        controlador.agregarIngrediente(tomate);
    }

    @Test
    void agregarIngredienteRechazaNullEIdsDuplicados() {
        assertThrows(IllegalArgumentException.class, () -> controlador.agregarIngrediente(null));
        assertThrows(IllegalArgumentException.class,
                () -> controlador.agregarIngrediente(new Ingredientes(1, "Queso", 10)));
        assertEquals(1, controlador.listarIngredientes().size());
    }

    @Test
    void buscarPorIdEncuentraElIngredienteODevuelveVacio() {
        assertSame(tomate, controlador.buscarPorId(1).orElseThrow());
        assertTrue(controlador.buscarPorId(99).isEmpty());
    }

    @Test
    void listarIngredientesDevuelveUnaCopia() {
        controlador.listarIngredientes().clear();

        assertEquals(1, controlador.listarIngredientes().size());
    }

    @Test
    void eliminarIngredienteSoloEliminaSiExiste() {
        assertTrue(controlador.eliminarIngrediente(1));
        assertFalse(controlador.eliminarIngrediente(1));
        assertTrue(controlador.listarIngredientes().isEmpty());
    }

    @Test
    void exportarEImportarConservaLosDatosIncluidoElId(@TempDir Path dir) throws IOException {
        controlador.agregarIngrediente(new Ingredientes(7, "Queso", 10));
        Path fichero = dir.resolve("ingredientes.csv");

        controlador.exportarIngredientes(fichero);
        ControladorIngrediente otro = new ControladorIngrediente(new InMemoryIngredienteDao());
        otro.importarIngredientes(fichero);

        List<Ingredientes> importados = otro.listarIngredientes();
        assertEquals(2, importados.size());
        assertEquals("Tomate", importados.get(0).getNombre());
        assertEquals(20, importados.get(0).getStock());
        assertEquals("Queso", importados.get(1).getNombre());
        assertEquals(10, importados.get(1).getStock());
        assertEquals(List.of(1, 7), importados.stream().map(Ingredientes::getId).toList());
    }

    @Test
    void importarSustituyeLosIngredientesAnteriores(@TempDir Path dir) throws IOException {
        Path fichero = dir.resolve("ingredientes.csv");
        controlador.exportarIngredientes(fichero);
        ControladorIngrediente otro = new ControladorIngrediente(new InMemoryIngredienteDao());
        otro.agregarIngrediente(new Ingredientes(50, "Albahaca", 5));

        otro.importarIngredientes(fichero);

        assertEquals(1, otro.listarIngredientes().size());
        assertEquals("Tomate", otro.listarIngredientes().get(0).getNombre());
    }

    @Test
    void importarDeUnFicheroInexistenteLanzaIOException(@TempDir Path dir) {
        assertThrows(NoSuchFileException.class, () -> controlador.importarIngredientes(dir.resolve("no-existe.csv")));
        assertEquals(1, controlador.listarIngredientes().size());
    }

    @Test
    void importarDeUnFicheroInvalidoLanzaIOExceptionYNoCambiaLosIngredientes(@TempDir Path dir) throws IOException {
        Path fichero = dir.resolve("roto.csv");
        Files.writeString(fichero, "id;nombre;stock\n1;Tomate;muchos\n");

        assertThrows(IOException.class, () -> controlador.importarIngredientes(fichero));
        assertEquals(1, controlador.listarIngredientes().size());
    }

    @Test
    void importarConIdsRepetidosLanzaIOExceptionYNoCambiaLosIngredientes(@TempDir Path dir) throws IOException {
        Path fichero = dir.resolve("repetidos.csv");
        Files.writeString(fichero, "id;nombre;stock\n3;Queso;10\n3;Jamón;4\n");

        assertThrows(IOException.class, () -> controlador.importarIngredientes(fichero));
        assertEquals(1, controlador.listarIngredientes().size());
        assertSame(tomate, controlador.listarIngredientes().get(0));
    }
}
