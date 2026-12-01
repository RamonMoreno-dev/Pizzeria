package org.example.model.pedido;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class Pizza extends Producto {
    private final Map<SIZE, Double> config = new EnumMap<>(SIZE.class);
    private boolean esVegano;
    private final List<Ingredientes> ingredientes = new ArrayList<>();

    @Override public Map<SIZE, Double> getConfig() { return config; }
    @Override public List<Ingredientes> getIngredientes() { return ingredientes; }
    @Override public void addIngrediente(Ingredientes i) { ingredientes.add(i); }
    @Override public void setConfig(SIZE size, Double precio) { config.put(size, precio); }

    public void setIngredientes(List<Ingredientes> ingredientes) {
        this.ingredientes.clear();
        this.ingredientes.addAll(ingredientes);
    }

    public Pizza() {
        super();
    }

    public Pizza(int id, String nombre, double precio) {
        super(id, nombre, precio);
    }

    public Pizza(int id, String nombre, double precio, boolean esVegano) {
        this(id, nombre, precio);
        this.esVegano = esVegano;
    }

    public Pizza(int id, String nombre, double precio, SIZE size) {
        this(id, nombre, precio);
        setConfig(size, precio);
    }

    public void setConfig(Map<SIZE, Double> config) {
        this.config.clear();
        this.config.putAll(config);
    }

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
