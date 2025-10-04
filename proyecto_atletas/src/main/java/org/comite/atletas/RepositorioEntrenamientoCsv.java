
package org.comite.atletas;

import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

// Guarda y lee entrenamientos en csv
public class RepositorioEntrenamientoCsv {
    private final Path archivo;

    public RepositorioEntrenamientoCsv(Path archivo) { this.archivo = archivo; }

    public List<Entrenamiento> listar() {
        List<Entrenamiento> r = new ArrayList<>();
        for (String[] f : CsvUtil.leer(archivo)) {
            if (f.length < 7) continue;
            int id = Integer.parseInt(f[0]);
            int idAtleta = Integer.parseInt(f[1]);
            LocalDate fecha = LocalDate.parse(f[2]);
            String tipo = f[3];
            double valor = Double.parseDouble(f[4]);
            String ubicacion = f[5];
            String pais = f[6];
            r.add(new Entrenamiento(id, idAtleta, fecha, tipo, valor, ubicacion, pais));
        }
        return r;
    }

    public void guardar(List<Entrenamiento> lista) {
        List<String[]> filas = new ArrayList<>();
        for (Entrenamiento e : lista) {
            filas.add(new String[]{
                String.valueOf(e.getId()),
                String.valueOf(e.getIdAtleta()),
                e.getFecha().toString(),
                e.getTipo(),
                String.valueOf(e.getValor()),
                e.getUbicacion(),
                e.getPais() == null ? "" : e.getPais()
            });
        }
        CsvUtil.escribir(archivo, filas);
    }
}
