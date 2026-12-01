package org.example.model.pedido;

import java.util.EnumMap;
import java.util.Map;

public class Bebida extends Producto {
    private Map<SIZE, Double> config = new EnumMap<>(SIZE.class);

    public Bebida() {
        super();
    }

    public Bebida(String nombre, double precio) {
        super(nombre, precio);
    }

    public Bebida(int id, String nombre, double precio) {
        super(id, nombre, precio);
    }

    @Override public Map<SIZE, Double> getConfig() { return config; }
    public void setConfig(Map<SIZE, Double> config) { this.config = config; }
}
