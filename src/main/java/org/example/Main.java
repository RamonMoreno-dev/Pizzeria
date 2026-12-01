package org.example;

import org.example.databaseConfig.SchemaInitializer;
import org.example.ficheros.GestorCsvIngredientes;
import org.example.ficheros.GestorGsonPedidos;
import org.example.ficheros.GestorJsonProductos;
import org.example.model.pedido.Ingredientes;
import org.example.model.pedido.EstadoPedido;
import org.example.model.pedido.LineaPedido;
import org.example.model.pedido.Pedido;
import org.example.model.pedido.Pizza;
import org.example.model.pedido.Producto;
import org.example.model.pedido.SIZE;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException, SQLException {
        SchemaInitializer.crearTablas();

    }

}
