
package org.comite.atletas;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;

// Gestion de atletas
public class ServicioAtleta {
    private final RepositorioAtletaCsv repo;
    private final List<Atleta> cache;
    private int secuencia;

    public ServicioAtleta(Path archivo) {
        this.repo = new RepositorioAtletaCsv(archivo);
        this.cache = new ArrayList<>(repo.listar());
        this.secuencia = cache.stream().mapToInt(Atleta::getId).max().orElse(0);
    }

    public Atleta registrar(String nombre, int edad, String disciplina, String departamento, String nacionalidad, LocalDate fecha) {
        int id = ++secuencia;
        Atleta a = new Atleta(id, nombre, edad, disciplina, departamento, nacionalidad, fecha);
        cache.add(a);
        repo.guardar(cache);
        return a;
    }

    public List<Atleta> listar() {
        return Collections.unmodifiableList(cache);
    }

    public Optional<Atleta> buscarPorId(int id) {
        return cache.stream().filter(a -> a.getId() == id).findFirst();
    }
}
