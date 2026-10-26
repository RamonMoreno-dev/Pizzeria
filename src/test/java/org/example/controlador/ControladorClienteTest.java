package org.example.controlador;

import org.example.model.Cliente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControladorClienteTest {
    private List<Cliente> clientes;
    private Cliente cliente;

    @BeforeEach
    void setUp() {
        clientes = new ArrayList<>();
        cliente = new Cliente("ramon@example.com", "clave123", 1);
        clientes.add(cliente);
    }

    @Test
    void loginEncuentraClienteIgnorandoMayusculasEnEmail() {
        Cliente credenciales = new Cliente("RAMON@example.com", "clave123", 0);

        assertSame(cliente, ControladorCliente.login(credenciales, clientes));
    }

    @Test
    void loginDevuelveNullSiLasCredencialesNoCoinciden() {
        assertNull(ControladorCliente.login(
                new Cliente("ramon@example.com", "incorrecta", 0), clientes));
        assertNull(ControladorCliente.login(
                new Cliente("otro@example.com", "clave123", 0), clientes));
    }

    @Test
    void loginDevuelveNullSiLaSolicitudOLaListaSonNull() {
        assertNull(ControladorCliente.login(null, clientes));
        assertNull(ControladorCliente.login(cliente, null));
    }

    @Test
    void signUpAgregaUnClienteNuevo() throws Exception {
        Cliente nuevo = new Cliente("nuevo@example.com", "pass", 2);

        assertTrue(ControladorCliente.signUp(nuevo, clientes));
        assertEquals(2, clientes.size());
        assertSame(nuevo, clientes.get(1));
    }

    @Test
    void signUpRechazaEmailDuplicadoSinDistinguirMayusculas() {
        Cliente duplicado = new Cliente("RAMON@example.com", "otra", 2);

        assertThrows(IllegalArgumentException.class,
                () -> ControladorCliente.signUp(duplicado, clientes));
        assertEquals(1, clientes.size());
    }

    @Test
    void signUpRechazaArgumentosNull() {
        assertThrows(IllegalArgumentException.class,
                () -> ControladorCliente.signUp(null, clientes));
        assertThrows(IllegalArgumentException.class,
                () -> ControladorCliente.signUp(cliente, null));
    }

    @Test
    void actualizarClienteReemplazaPorIdYConservaElTamano() {
        Cliente actualizado = new Cliente("actualizado@example.com", "nueva", 1);

        assertTrue(ControladorCliente.actualizarCliente(actualizado, clientes));
        assertEquals(1, clientes.size());
        assertSame(actualizado, clientes.get(0));
    }

    @Test
    void actualizarClienteConservaLaPosicionYNoModificaLosDemas() {
        Cliente primero = new Cliente("primero@example.com", "pass", 10);
        Cliente original = new Cliente("medio@example.com", "pass", 11);
        Cliente ultimo = new Cliente("ultimo@example.com", "pass", 12);
        List<Cliente> lista = new ArrayList<>(List.of(primero, original, ultimo));
        Cliente actualizado = new Cliente("medio.nuevo@example.com", "nueva", 11);

        assertTrue(ControladorCliente.actualizarCliente(actualizado, lista));

        assertEquals(3, lista.size());
        assertSame(primero, lista.get(0));
        assertSame(actualizado, lista.get(1));
        assertSame(ultimo, lista.get(2));
    }

    @Test
    void actualizarClienteDevuelveFalseSiNoEncuentraIdORecibeNull() {
        assertFalse(ControladorCliente.actualizarCliente(
                new Cliente("otro@example.com", "pass", 99), clientes));
        assertFalse(ControladorCliente.actualizarCliente(null, clientes));
        assertFalse(ControladorCliente.actualizarCliente(cliente, null));
    }

    @Test
    void listarClientesDevuelveCopiaDeLaLista() {
        ControladorCliente controlador = new ControladorCliente(clientes);

        List<Cliente> resultado = controlador.listarClientes();
        resultado.clear();

        assertEquals(1, clientes.size());
    }
}
