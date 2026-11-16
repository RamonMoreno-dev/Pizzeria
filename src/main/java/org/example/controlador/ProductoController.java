package org.example.controlador;
import org.example.model.Cliente;
import org.example.model.pedido.Producto;
import org.example.model.pedido.Pedido;

import java.util.ArrayList;
import java.util.List;

public class ProductoController {

    private final List<Producto> productos = new ArrayList<>();

    public void agregarProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser null.");
        }
        productos.add(producto);
    }


    public Producto buscarPorId(int id) {
        for (Producto producto : productos) {
            if (producto.getId() == id) {
                return producto;
            }
        }

        return null;
    }

    public List<Producto> listarProductos() {
        return new ArrayList<>(productos);
    }

    public boolean eliminarProducto(int id) {
        Producto producto = buscarPorId(id);

        if (producto == null) {
            return false;
        }

        return productos.remove(producto);
    }
    public static boolean actualizarProducto(Producto producto, List<Producto> listaProducto) {
        if (producto == null || listaProducto == null) {
            return false;
        }

        for (int i = 0; i < listaProducto.size(); i++) {
            if (listaProducto.get(i).getId() == producto.getId()) {
                listaProducto.set(i, producto);
                return true;
            }
        }
        return false;
    }
}
