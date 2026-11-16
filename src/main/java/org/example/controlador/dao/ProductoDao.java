package org.example.controlador.dao;

import org.example.controlador.dao.Dao;
import org.example.model.pedido.Ingredientes;
import org.example.model.pedido.Producto;

import java.util.List;

public interface ProductoDao extends Dao<Producto> {
    List<Ingredientes> findIngredientesByProducto(int productoId);
}
