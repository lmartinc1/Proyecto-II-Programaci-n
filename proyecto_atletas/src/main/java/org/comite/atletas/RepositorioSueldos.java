package org.comite.atletas;

import java.nio.file.*;
import java.util.*;

public class RepositorioSueldos {
    private final Path archivo;
    private final Map<Integer, Double> sueldoBase = new HashMap<>();
    private final Map<Integer, String> esquema = new HashMap<>();

    public RepositorioSueldos(Path archivo) {
        this.archivo = archivo;
        for (String[] f : CsvUtil.leer(archivo)) {
            if (f.length < 3) continue;
            int id = Integer.parseInt(f[0]);
            double sueldo = Double.parseDouble(f[1]);
            String esquemaPago = f[2].trim();
            sueldoBase.put(id, sueldo);
            esquema.put(id, esquemaPago);
        }
    }

    public double sueldoBase(int idAtleta) { return sueldoBase.getOrDefault(idAtleta, 0.0); }
    public String esquemaPago(int idAtleta) { return esquema.getOrDefault(idAtleta, "MENSUAL"); }
}
