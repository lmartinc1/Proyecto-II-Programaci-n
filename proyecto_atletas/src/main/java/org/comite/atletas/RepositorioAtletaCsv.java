
package org.comite.atletas;

import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

// Guarda y lee atletas en csv
public class RepositorioAtletaCsv {
    private final Path archivo;

    public RepositorioAtletaCsv(Path archivo) { this.archivo = archivo; }

    public List<Atleta> listar() {
        List<Atleta> r = new ArrayList<>();
        for (String[] f : CsvUtil.leer(archivo)) {
            if (f.length < 7) continue;
            int id = Integer.parseInt(f[0]);
            String nombre = f[1];
            int edad = Integer.parseInt(f[2]);
            String disciplina = f[3];
            String departamento = f[4];
            String nacionalidad = f[5];
            LocalDate fecha = LocalDate.parse(f[6]);
            r.add(new Atleta(id, nombre, edad, disciplina, departamento, nacionalidad, fecha));
        }
        return r;
    }

    public void guardar(List<Atleta> lista) {
        List<String[]> filas = new ArrayList<>();
        for (Atleta a : lista) {
            filas.add(new String[]{
                String.valueOf(a.getId()),
                a.getNombre(),
                String.valueOf(a.getEdad()),
                a.getDisciplina(),
                a.getDepartamento(),
                a.getNacionalidad(),
                a.getFechaIngreso().toString()
            });
        }
        CsvUtil.escribir(archivo, filas);
    }
}
