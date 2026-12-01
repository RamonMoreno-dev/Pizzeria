package org.example.model.pedido;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.util.List;
import java.util.Map;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "tipo"

)
@JsonSubTypes({
        @JsonSubTypes.Type(value = Bebida.class, name = "Bebida"),
        @JsonSubTypes.Type(value = Pasta.class, name = "Pasta"),
        @JsonSubTypes.Type(value = Pizza.class, name = "Pizza")
})

public abstract class Producto {
    @JsonIgnore
    protected int id;
    protected String nombre;
    protected double precio;


    public List<Ingredientes> getIngredientes() {
        return List.of();
    }

    public Map<SIZE, Double> getConfig() {
        return Map.of();
    }

    // Los usa el DAO al leer; solo las subclases que los tengan los sobrescriben
    public void addIngrediente(Ingredientes ingrediente) {
        throw new UnsupportedOperationException(getClass().getSimpleName() + " no tiene ingredientes");
    }

    public void setConfig(SIZE size, Double precio) {
        throw new UnsupportedOperationException(getClass().getSimpleName() + " no tiene config");
    }

    public Producto(String nombre, double precio) {
        this.nombre = nombre;
        this.precio = precio;
    }

    public Producto(int id, String nombre, double precio) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
    }

    public Producto() {
        super();
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

}
