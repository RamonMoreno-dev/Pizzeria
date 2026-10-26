package org.example.ficheros;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.example.model.pedido.Pedido;

import java.io.*;
import java.lang.reflect.Type;
import java.util.List;

public class GestorGsonPedidos {
    private static Gson crearGson() {
        return new GsonBuilder()
                .setPrettyPrinting()
                .create();
    }

    public static void exportarPedidos(List<Pedido> pedidos) throws IOException {
        try (Writer writer = new FileWriter("pedidos.json")) {
            crearGson().toJson(pedidos, writer);
        }
    }

    public static List<Pedido> importarPedidos() throws IOException {
        try (Reader reader = new FileReader("pedidos.json")) {
            Type tipo = new TypeToken<List<Pedido>>() {}.getType();
            return crearGson().fromJson(reader, tipo);
        }
    }
}
