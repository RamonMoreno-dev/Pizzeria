package org.example.ficheros;

import com.opencsv.CSVWriter;
import org.example.model.pedido.Ingredientes;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class GestorCsvIngredientes {
    public static void exportarIngredientesCsv(List<Ingredientes> ingredientes) throws IOException {
        try (CSVWriter writer = new CSVWriter(
                new FileWriter("ingredientes.csv"),
                ';',
                CSVWriter.NO_QUOTE_CHARACTER,
                CSVWriter.DEFAULT_ESCAPE_CHARACTER,
                CSVWriter.DEFAULT_LINE_END)) {
            writer.writeNext(new String[]{"nombre", "Stock disponible", "esVegano"});
            for (Ingredientes ingrediente : ingredientes) {
                writer.writeNext(new String[]{
                        ingrediente.getNombre(),
                        String.valueOf(ingrediente.getStock()),
                        String.valueOf(ingrediente.isEsVegano())
                });
            }
        }
    }

    public static List<Ingredientes> importarIngredientesCsv() throws IOException {
        List<Ingredientes> ingredientes = new ArrayList<>();
        List<String> filas = Files.readAllLines(Path.of("ingredientes.csv"));

        for (int i = 1; i < filas.size(); i++) {
            String[] columnas = filas.get(i).split(";");
            ingredientes.add(new Ingredientes(
                    0,
                    columnas[0],
                    Integer.parseInt(columnas[1]),
                    Boolean.parseBoolean(columnas[2])
            ));
        }
        return ingredientes;
    }
}
