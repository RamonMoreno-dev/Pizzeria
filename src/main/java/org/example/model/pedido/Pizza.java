package org.example.model.pedido;

import java.util.EnumMap;
import java.util.Map;

public class Pizza extends Producto {
    private Map<SIZE, Double> config;
    private boolean esVegano;

    public Pizza() {
        super();
        this.config = new EnumMap<>(SIZE.class);
    }

    public Pizza(int id, String nombre, double precio) {
        super(id, nombre, precio);
        this.config = new EnumMap<>(SIZE.class);
    }

    public Pizza(int id, String nombre, double precio, boolean esVegano) {
        this(id, nombre, precio);
        this.esVegano = esVegano;
    }

    public Map<SIZE, Double> getConfig() { return config; }
    public void setConfig(Map<SIZE, Double> config) { this.config = config; }

    public boolean isEsVegano() { return esVegano; }
    public void setEsVegano(boolean esVegano) { this.esVegano = esVegano; }

    @Override
    public String toString() {
        return "Pizza{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", precio=" + precio +
                ", esVegano=" + esVegano +
                ", config=" + config +
                '}';
    }


}
