package org.example.controlador;


import org.example.model.Cliente;

import java.lang.ref.Cleaner;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ControladorCliente {
    private final List<Cliente> clientes;

    public ControladorCliente() {
        this(new ArrayList<>());
    }

    public ControladorCliente(List<Cliente> clientes) {
        this.clientes = clientes;
    }

    public static Cliente login(Cliente cliente, List<Cliente> listaCliente){
        if (cliente == null || listaCliente == null) {
            return null;
        }

        return listaCliente.stream().filter(c -> c.getEmail().equalsIgnoreCase(cliente.getEmail()) && c.getPassword().equals(cliente.getPassword())).findFirst().orElse(null);

    }
    public static boolean signUp(Cliente registro,  List<Cliente> listaUsuario) throws Exception {

        if (registro == null || listaUsuario == null) {
            throw new IllegalArgumentException("El cliente y la lista son obligatorios.");
        }

        for(Cliente c : listaUsuario){
            if(c.getEmail().equalsIgnoreCase(registro.getEmail())){
                throw new IllegalArgumentException();
            }
        }
        listaUsuario.add(registro);
        return true;
    }
    public static boolean actualizarCliente(Cliente cliente, List<Cliente> listaCliente){

        if (cliente == null || listaCliente == null){
            return false;
        }

        for (int i = 0; i < listaCliente.size(); i++) {
            if (listaCliente.get(i).getId() == cliente.getId()) {
                listaCliente.set(i, cliente);
                return true;
            }
        }
        return false;
    }

    public List<Cliente> listarClientes() {
        return new ArrayList<>(clientes);
    }


}
