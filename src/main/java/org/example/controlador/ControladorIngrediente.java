package org.example.controlador;

import org.example.controlador.dao.IngredienteDao;
import org.example.controlador.dao.impl.JdbcIngredienteDao;
import org.example.ficheros.GestorCsvIngredientes;
import org.example.model.pedido.Ingredientes;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ControladorIngrediente {
    private final IngredienteDao ingredienteDao;

    public ControladorIngrediente() {
        this(JdbcIngredienteDao.getInstance());
    }

    public ControladorIngrediente(IngredienteDao ingredienteDao) {
        if (ingredienteDao == null) {
            throw new IllegalArgumentException("El DAO de ingredientes es obligatorio.");
        }
        this.ingredienteDao = ingredienteDao;
    }

    public void agregarIngrediente(Ingredientes ingrediente) {
        if (ingrediente == null) {
            throw new IllegalArgumentException("El ingrediente no puede ser null.");
        }
        if (ingrediente.getId() > 0 && ingredienteDao.findById(ingrediente.getId()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un ingrediente con id " + ingrediente.getId());
        }
        ingredienteDao.save(ingrediente);
    }

    public Optional<Ingredientes> buscarPorId(int id) {
        return ingredienteDao.findById(id);
    }

    public List<Ingredientes> listarIngredientes() {
        return new ArrayList<>(ingredienteDao.findAll());
    }

    public boolean actualizarIngrediente(Ingredientes ingrediente) {
        if (ingrediente == null) {
            return false;
        }
        return ingredienteDao.update(ingrediente);
    }

    public boolean eliminarIngrediente(int id) {
        return ingredienteDao.delete(id);
    }

    public void exportarIngredientes(Path ruta) throws IOException {
        GestorCsvIngredientes.exportar(ingredienteDao.findAll(), ruta);
    }

    public void importarIngredientes(Path ruta) throws IOException {
        List<Ingredientes> importados = GestorCsvIngredientes.importar(ruta);
        long idsUnicos = importados.stream().map(Ingredientes::getId).distinct().count();
        if (idsUnicos != importados.size()) {
            throw new IOException("El fichero " + ruta + " tiene ingredientes con el mismo id");
        }

        for (Ingredientes actual : ingredienteDao.findAll()) {
            ingredienteDao.delete(actual.getId());
        }
        for (Ingredientes nuevo : importados) {
            ingredienteDao.save(nuevo);
        }
    }
}
