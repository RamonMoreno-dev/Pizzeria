package org.example.controlador;

import org.example.controlador.dao.ProductoDao;
import org.example.controlador.dao.impl.JdbcProductoDao;
import org.example.ficheros.GestorJsonProductos;
import org.example.model.pedido.Producto;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ControladorProducto {
    private final ProductoDao productoDao;

    public ControladorProducto() {
        this(JdbcProductoDao.getInstance());
    }

    public ControladorProducto(ProductoDao productoDao) {
        if (productoDao == null) {
            throw new IllegalArgumentException("El DAO de productos es obligatorio.");
        }
        this.productoDao = productoDao;
    }

    public void agregarProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser null.");
        }
        if (producto.getId() > 0 && productoDao.findById(producto.getId()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un producto con id " + producto.getId());
        }
        productoDao.save(producto);
    }

    public Optional<Producto> buscarPorId(int id) {
        return productoDao.findById(id);
    }

    public List<Producto> listarProductos() {
        return new ArrayList<>(productoDao.findAll());
    }

    public boolean eliminarProducto(int id) {
        return productoDao.delete(id);
    }

    public boolean actualizarProducto(Producto producto) {
        if (producto == null) {
            return false;
        }
        return productoDao.update(producto);
    }

    public void exportarProductos(Path ruta) throws IOException {
        GestorJsonProductos.exportar(productoDao.findAll(), ruta);
    }

    public void importarProductos(Path ruta) throws IOException {
        List<Producto> importados = GestorJsonProductos.importar(ruta);
        int siguienteId = 1;
        for (Producto producto : importados) {
            producto.setId(siguienteId++);
        }

        for (Producto actual : productoDao.findAll()) {
            productoDao.delete(actual.getId());
        }
        for (Producto nuevo : importados) {
            productoDao.save(nuevo);
        }
    }
}
