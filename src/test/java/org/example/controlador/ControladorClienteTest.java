package org.example.controlador;

import org.example.controlador.dao.InMemoryClienteDao;
import org.example.model.cliente.Cliente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControladorClienteTest {
    private ControladorCliente controlador;
    private Cliente ramon;

    @BeforeEach
    void setUp() {
        controlador = new ControladorCliente(new InMemoryClienteDao());
        ramon = registrar("ramon@example.com", "clave123", "12345678A", "600000000", "Calle Mayor 1");
    }

    @Test
    void signUpGuardaLosDatosDelCliente() {
        assertEquals("ramon@example.com", ramon.getEmail());
        assertEquals("12345678A", ramon.getDni());
        assertEquals("600000000", ramon.getTelefono());
        assertEquals("Calle Mayor 1", ramon.getDireccion());
        assertSame(ramon, controlador.listarClientes().get(0));
    }

    @Test
    void signUpRechazaContrasenyaVaciaONula() {
        assertThrows(IllegalArgumentException.class,
                () -> registrar("otro@example.com", null, null, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> registrar("otro@example.com", " ", null, null, null));
        assertEquals(1, controlador.listarClientes().size());
    }

    @Test
    void signUpRechazaEmailDuplicadoSinDistinguirMayusculas() {
        assertThrows(IllegalArgumentException.class,
                () -> registrar("RAMON@example.com", "otra", null, null, null));
        assertEquals(1, controlador.listarClientes().size());
    }

    @Test
    void signUpRechazaEmailNoValido() {
        assertThrows(IllegalArgumentException.class,
                () -> registrar("sin-arroba", "pass", null, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> registrar(null, "pass", null, null, null));
        assertEquals(1, controlador.listarClientes().size());
    }

    @Test
    void loginEncuentraClienteIgnorandoMayusculasEnElEmail() {
        assertSame(ramon, controlador.login(new Cliente("RAMON@example.com", "clave123")).orElseThrow());
    }

    @Test
    void loginDevuelveVacioSiLasCredencialesNoCoinciden() {
        assertTrue(controlador.login(new Cliente("ramon@example.com", "incorrecta")).isEmpty());
        assertTrue(controlador.login(new Cliente("otro@example.com", "clave123")).isEmpty());
        assertTrue(controlador.login(null).isEmpty());
        Cliente sinPassword = new Cliente();
        sinPassword.setEmail("ramon@example.com");
        assertTrue(controlador.login(sinPassword).isEmpty());
    }

    @Test
    void actualizarClienteReemplazaPorEmailConservandoLaPosicion() {
        Cliente segundo = registrar("segundo@example.com", "pass", null, null, null);
        Cliente tercero = registrar("tercero@example.com", "pass", null, null, null);
        Cliente actualizado = new Cliente("segundo@example.com", "nueva", "99999999Z",
                "611111111", "Otra calle");
        actualizado.setId(segundo.getId());

        assertTrue(controlador.actualizarCliente(actualizado));

        List<Cliente> clientes = controlador.listarClientes();
        assertEquals(3, clientes.size());
        assertSame(ramon, clientes.get(0));
        assertSame(actualizado, clientes.get(1));
        assertSame(tercero, clientes.get(2));
    }

    @Test
    void actualizarClientePuedeConservarSuPropioEmail() {
        Cliente actualizado = new Cliente("ramon@example.com", "clave123", "12345678A",
                "622222222", "Nueva dirección");
        actualizado.setId(ramon.getId());

        assertTrue(controlador.actualizarCliente(actualizado));
        assertEquals("Nueva dirección", controlador.listarClientes().get(0).getDireccion());
    }

    @Test
    void actualizarClienteBuscaPorEmail() {
        Cliente segundo = registrar("segundo@example.com", "pass", null, null, null);
        Cliente actualizado = new Cliente("segundo@example.com", "otra");
        actualizado.setId(segundo.getId());

        assertTrue(controlador.actualizarCliente(actualizado));
        assertEquals("otra", controlador.listarClientes().get(1).getPassword());
    }

    @Test
    void actualizarClienteDevuelveFalseSiNoExisteOEsNull() {
        assertFalse(controlador.actualizarCliente(new Cliente("otro@example.com", "pass")));
        assertFalse(controlador.actualizarCliente(null));
    }


    @Test
    void listarClientesDevuelveUnaCopia() {
        controlador.listarClientes().clear();

        assertEquals(1, controlador.listarClientes().size());
    }

    @Test
    void elClienteRechazaEmailsNoValidos() {
        assertThrows(IllegalArgumentException.class, () -> new Cliente("sin-arroba", "pass"));
        assertThrows(IllegalArgumentException.class, () -> new Cliente(null, "pass"));
        assertThrows(IllegalArgumentException.class, () -> ramon.setEmail("tampoco@"));
    }

    @Test
    void toStringNoMuestraLaPassword() {
        assertFalse(ramon.toString().contains("clave123"));
    }

    private Cliente registrar(String email, String password, String dni, String telefono, String direccion) {
        Cliente cliente = new Cliente(email, password, dni, telefono, direccion);
        return controlador.signUp(cliente);
    }
}
