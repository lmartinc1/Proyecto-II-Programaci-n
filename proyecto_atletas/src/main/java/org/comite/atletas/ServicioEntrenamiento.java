
package org.comite.atletas;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

// Gestion de entrenamientos
public class ServicioEntrenamiento {
    private final RepositorioEntrenamientoCsv repo;
    private final List<Entrenamiento> cache;
    private int secuencia;

    public ServicioEntrenamiento(Path archivo) {
        this.repo = new RepositorioEntrenamientoCsv(archivo);
        this.cache = new ArrayList<>(repo.listar());
        this.secuencia = cache.stream().mapToInt(Entrenamiento::getId).max().orElse(0);
    }

    public Entrenamiento registrar(int idAtleta, LocalDate fecha, String tipo, double valor, String ubicacion, String pais) {
        int id = ++secuencia;
        if ("internacional".equalsIgnoreCase(ubicacion) && (pais == null || pais.isBlank())) {
            pais = "Desconocido";
        }
        Entrenamiento e = new Entrenamiento(id, idAtleta, fecha, tipo, valor, ubicacion, pais);
        cache.add(e);
        repo.guardar(cache);
        return e;
    }

    public List<Entrenamiento> listarPorAtleta(int idAtleta) {
        return cache.stream().filter(e -> e.getIdAtleta() == idAtleta)
                .sorted(Comparator.comparing(Entrenamiento::getFecha))
                .collect(Collectors.toList());
    }

    public List<Entrenamiento> listarTodos() {
        return Collections.unmodifiableList(cache);
    }
}
