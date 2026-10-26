package org.example.model.pedido;

import java.util.List;

public class Pasta extends Producto{
    private List<Ingredientes> ingredientes;

    public Pasta(int id, String nombre, double precio) {
        super(id, nombre, precio);
    }
    public Pasta() {
        super();
    }
}
