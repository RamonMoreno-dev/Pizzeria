package org.example.ficheros;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.example.model.pedido.Producto;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Exporta e importa productos en JSON con Jackson (el id de producto no se escribe). */
public final class GestorJsonProductos {
    private static final ObjectMapper MAPPER = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    private static final TypeReference<List<Producto>> TIPO_LISTA = new TypeReference<>() { };

    private GestorJsonProductos() {
    }

    public static void exportar(List<Producto> productos, Path ruta) throws IOException {
        try (OutputStream salida = Files.newOutputStream(ruta)) {
            // writerFor con el tipo de la lista: necesario para que se escriba "tipo" en cada elemento
            MAPPER.writerFor(TIPO_LISTA).writeValue(salida, productos);
        }
    }

    public static List<Producto> importar(Path ruta) throws IOException {
        try (InputStream entrada = Files.newInputStream(ruta)) {
            return MAPPER.readValue(entrada, TIPO_LISTA);
        }
    }
}
