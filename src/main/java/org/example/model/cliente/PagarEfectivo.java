package org.example.model.cliente;

public class PagarEfectivo implements Pagable {
    @Override
    public String pagar(double cantidad) {
        return "Pagando " + cantidad + " efectivo";
    }
}
