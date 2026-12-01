package org.example.ficheros;

import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.bean.HeaderColumnNameMappingStrategy;
import com.opencsv.bean.StatefulBeanToCsv;
import com.opencsv.bean.StatefulBeanToCsvBuilder;
import com.opencsv.exceptions.CsvException;
import com.opencsv.exceptions.CsvRequiredFieldEmptyException;
import org.example.model.pedido.Ingredientes;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

/** Exporta e importa ingredientes en CSV (separador ';') con OpenCSV y @CsvBindByName. */
public final class GestorCsvIngredientes {
    private static final char SEPARADOR = ';';
    // Mismos nombres que en @CsvBindByName, en el orden en que se escriben las columnas.
    private static final List<String> CABECERA = List.of("id", "nombre", "stock");

    private GestorCsvIngredientes() {
    }

    public static void exportar(List<Ingredientes> ingredientes, Path ruta) throws IOException {
        try (Writer escritor = Files.newBufferedWriter(ruta, StandardCharsets.UTF_8)) {
            if (ingredientes.isEmpty()) {
                // OpenCSV deduce la cabecera del primer bean, así que sin beans no escribiría nada
                escritor.write(String.join(String.valueOf(SEPARADOR), CABECERA));
                escritor.write(System.lineSeparator());
                return;
            }
            StatefulBeanToCsv<Ingredientes> csv = new StatefulBeanToCsvBuilder<Ingredientes>(escritor)
                    .withMappingStrategy(crearEstrategiaDeEscritura())
                    .withSeparator(SEPARADOR)
                    .withApplyQuotesToAll(false)
                    .build();
            csv.write(ingredientes);
        } catch (CsvException e) {
            throw new IOException("No se pudieron exportar los ingredientes a " + ruta, e);
        }
    }

    public static List<Ingredientes> importar(Path ruta) throws IOException {
        try (Reader lector = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
            return new CsvToBeanBuilder<Ingredientes>(lector)
                    .withType(Ingredientes.class)
                    .withSeparator(SEPARADOR)
                    .build()
                    .parse();
        } catch (RuntimeException e) {
            throw new IOException("El fichero " + ruta + " no contiene ingredientes válidos", e);
        }
    }

    /**
     * Por defecto OpenCSV escribe la cabecera en mayúsculas y las columnas en orden alfabético.
     * Con esta estrategia se escribe tal y como está en CABECERA.
     */
    private static HeaderColumnNameMappingStrategy<Ingredientes> crearEstrategiaDeEscritura() {
        HeaderColumnNameMappingStrategy<Ingredientes> estrategia = new HeaderColumnNameMappingStrategy<>() {
            @Override
            public String[] generateHeader(Ingredientes bean) throws CsvRequiredFieldEmptyException {
                super.generateHeader(bean);
                return CABECERA.toArray(String[]::new);
            }
        };
        estrategia.setType(Ingredientes.class);
        estrategia.setColumnOrderOnWrite(Comparator.comparingInt(GestorCsvIngredientes::posicionColumna));
        return estrategia;
    }

    private static int posicionColumna(String columna) {
        return CABECERA.stream().map(String::toUpperCase).toList().indexOf(columna.toUpperCase());
    }
}
