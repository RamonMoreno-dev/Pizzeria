package org.example.ficheros;

import org.example.model.pedido.Ingredientes;
import org.example.model.pedido.EstadoPedido;
import org.example.model.pedido.LineaPedido;
import org.example.model.pedido.Pedido;
import org.example.model.pedido.Pizza;
import org.example.model.pedido.Producto;
import org.example.model.pedido.SIZE;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        List<Pedido> pedidos = new ArrayList<>();
        Pedido pedido = new Pedido();
        pedido.setId(1);
        pedido.setPrecioTotal(17.75f);
        pedido.setEstadoPedido(EstadoPedido.PENDIENTE);
        pedido.setLineaPedido(new ArrayList<>());
        pedido.agregarLinea(new LineaPedido(1, 2, new Pizza(1, "Margarita", 8.50, SIZE.MEDIANO)));
        pedidos.add(pedido);

        GestorGsonPedidos.exportarPedidos(pedidos);
        List<Pedido> pedidosImportados = GestorGsonPedidos.importarPedidos();
        System.out.println("Pedidos importados: " + pedidosImportados);
        System.out.println("Id del pedido: " + pedidosImportados.get(0).getId());

        List<Producto> productos = new ArrayList<>();
        productos.add(new Pizza(1, "Margarita", 8.50, SIZE.MEDIANO));
        productos.add(new Pizza(2, "Vegetal", 9.25, SIZE.GRANDE));

        GestorJsonProductos.exportarProductos(productos);
        List<Producto> productosImportados = GestorJsonProductos.importarProductos();
        System.out.println("Productos importados: " + productosImportados);

        List<Ingredientes> ingredientes = new ArrayList<>();
        ingredientes.add(new Ingredientes(1, "Tomate", 20, true));
        ingredientes.add(new Ingredientes(2, "Queso", 10, false));

        GestorCsvIngredientes.exportarIngredientesCsv(ingredientes);
        List<Ingredientes> ingredientesImportados = GestorCsvIngredientes.importarIngredientesCsv();

        System.out.println("Ingredientes importados: " + ingredientesImportados);
    }

}
