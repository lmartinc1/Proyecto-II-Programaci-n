
package org.comite.atletas;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

// Lee y escribe lineas csv simples
public class CsvUtil {
    public static List<String[]> leer(Path archivo) {
        List<String[]> filas = new ArrayList<>();
        if (!Files.exists(archivo)) return filas;
        try (BufferedReader br = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = br.readLine()) != null) {
                filas.add(linea.split(",", -1));
            }
        } catch (IOException e) { /* Error de io controlado */ }
        return filas;
    }

    public static void escribir(Path archivo, List<String[]> filas) {
        try {
            Files.createDirectories(archivo.getParent());
            try (BufferedWriter bw = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
                for (String[] f : filas) {
                    bw.write(String.join(",", f));
                    bw.newLine();
                }
            }
        } catch (IOException e) { /* Error de io controlado */ }
    }
}
