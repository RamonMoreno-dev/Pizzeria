package org.example.model.pedido;

import java.util.List;

public class Pasta extends Producto{
    private double precio;
    private boolean esVegano;

    @Override
    public double getPrecio() {
        return precio;
    }

    @Override
    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public boolean isEsVegano() {
        return esVegano;
    }

    public void setEsVegano(boolean esVegano) {
        this.esVegano = esVegano;
    }

    public Pasta(int id, String nombre, double precio, double precio1) {
        super(id, nombre, precio);
        this.precio = precio1;
    }
}
