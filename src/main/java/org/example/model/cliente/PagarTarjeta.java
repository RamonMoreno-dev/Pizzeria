package org.example.model.cliente;

public class PagarTarjeta implements Pagable {
    @Override
    public String pagar(double cantidad) {
        return "Pagando " + cantidad + " tarjeta";
    }
}
