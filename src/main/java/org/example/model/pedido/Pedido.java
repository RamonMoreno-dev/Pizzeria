package org.example.model.pedido;

import org.example.model.Pagable;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

public class Pedido {
    private int id;
    private LocalDate fecha;
    private float precioTotal;
    private EstadoPedido estadoPedido;
    private List<LineaPedido> lineaPedido = new java.util.ArrayList<>();

    private transient Pagable pagable;

    public List<LineaPedido> getLineaPedido() {
        return lineaPedido;
    }

    public void setLineaPedido(List<LineaPedido> pedido) {
        this.lineaPedido = pedido;
        calcularPrecioTotal();
    }

    public EstadoPedido getEstadoPedido() {
        return estadoPedido;
    }

    public void setEstadoPedido(EstadoPedido estadoPedido) {
        this.estadoPedido = estadoPedido;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public float getPrecioTotal() {
        return precioTotal;
    }


    public EstadoPedido getEstado() {
        return estadoPedido;
    }

    public void setEstado(EstadoPedido estado) {
        this.estadoPedido = estado;
    }

    public void agregarLinea(LineaPedido linea) {
        lineaPedido.add(linea);
        calcularPrecioTotal();
    }

    public void calcularPrecioTotal() {
        float total = 0;
        for (LineaPedido linea : lineaPedido) {
            total += linea.getProducto().getPrecio() * linea.getCantidad();
        }
        this.precioTotal = total;
    }

    public void setPrecioTotal(float v) {
        this.precioTotal = v;
    }
}
