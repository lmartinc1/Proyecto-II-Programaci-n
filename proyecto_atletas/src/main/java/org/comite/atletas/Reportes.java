
package org.comite.atletas;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

// Exporta reportes a csv y json
public class Reportes {
    public static void exportarCsvEstadisticas(Path archivo, List<Entrenamiento> lista) {
        try {
            Files.createDirectories(archivo.getParent());
            try (BufferedWriter bw = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
                bw.write("id_atleta,fecha,tipo,valor,ubicacion,pais");
                bw.newLine();
                for (Entrenamiento e : lista) {
                    bw.write(String.join(",",
                            String.valueOf(e.getIdAtleta()),
                            e.getFecha().toString(),
                            e.getTipo(),
                            String.valueOf(e.getValor()),
                            e.getUbicacion(),
                            e.getPais()==null? "": e.getPais()));
                    bw.newLine();
                }
            }
        } catch (IOException e) { /* Error de io controlado */ }
    }

    public static void exportarJson(Path archivo, List<?> objetos) {
        try {
            Files.createDirectories(archivo.getParent());
            try (BufferedWriter bw = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
                bw.write("[");
                for (int i=0;i<objetos.size();i++) {
                    bw.write(objetos.get(i).toString());
                    if (i < objetos.size()-1) bw.write(",");
                }
                bw.write("]");
            }
        } catch (IOException e) { /* Error de io controlado */ }
    }
}
