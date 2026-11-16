package org.example.ficheros;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.lang.Nullable;
import org.example.model.pedido.Producto;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class GestorJsonProductos {
    public static void exportarProductos(List<Producto> productos) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        File fichero = new File("productos.json");
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        objectMapper.writerFor(
                objectMapper.getTypeFactory().constructCollectionType(List.class, Producto.class))
                .writeValue(fichero, productos);
        System.out.println("Producto exportado exitosamente a productos.json");
    }

    public static List<Producto> importarProductos() throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        File fichero = new File("productos.json");
        if (!fichero.exists()) {
            System.out.println("El fichero no existe.");
            return null;
        }


        return objectMapper.readValue(fichero,
                objectMapper.getTypeFactory().constructCollectionType(List.class, Producto.class));
    }
}
