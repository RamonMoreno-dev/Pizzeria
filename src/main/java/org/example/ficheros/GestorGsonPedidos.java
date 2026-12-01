package org.example.ficheros;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import org.example.model.pedido.Pedido;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

/**
 * Exporta e importa una lista de pedidos en JSON. Cada pedido incluye el id del cliente.
 * Los campos transient (Pedido.pagable, LineaPedido.producto) no se escriben.
 */
public final class GestorGsonPedidos {
    private static final Type TIPO_LISTA = new TypeToken<List<Pedido>>() { }.getType();
    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(Date.class, new AdaptadorFecha().nullSafe())
            .setPrettyPrinting()
            .create();

    private GestorGsonPedidos() {
    }

    public static void exportar(List<Pedido> pedidos, Path ruta) throws IOException {
        try (Writer escritor = Files.newBufferedWriter(ruta, StandardCharsets.UTF_8)) {
            GSON.toJson(pedidos, TIPO_LISTA, escritor);
        }
    }

    public static List<Pedido> importar(Path ruta) throws IOException {
        try (Reader lector = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
            List<Pedido> pedidos = GSON.fromJson(lector, TIPO_LISTA);
            return pedidos == null ? new ArrayList<>() : pedidos;
        } catch (JsonParseException e) {
            throw new IOException("El fichero " + ruta + " no contiene pedidos válidos", e);
        }
    }

    /** La fecha (java.sql.Date) se escribe como texto ISO-8601 (yyyy-MM-dd), independiente del idioma del sistema. */
    private static final class AdaptadorFecha extends TypeAdapter<Date> {
        @Override
        public void write(JsonWriter salida, Date fecha) throws IOException {
            salida.value(fecha.toString());
        }

        @Override
        public Date read(JsonReader entrada) throws IOException {
            try {
                return Date.valueOf(entrada.nextString());
            } catch (IllegalArgumentException e) {
                throw new JsonParseException("Fecha no válida (se esperaba yyyy-MM-dd)", e);
            }
        }
    }
}
