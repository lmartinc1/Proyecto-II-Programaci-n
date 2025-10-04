package org.comite.atletas;

import java.nio.file.*;
import java.util.*;

public class RepositorioTarifas {
    private final Path archivo;
    private final Map<String, Double> porTipo = new HashMap<>();

    public RepositorioTarifas(Path archivo) {
        this.archivo = archivo;
        for (String[] f : CsvUtil.leer(archivo)) {
            if (f.length < 2) continue;
            porTipo.put(f[0].trim().toLowerCase(), Double.parseDouble(f[1]));
        }
    }

    public double tarifa(String tipo, double tarifaDefault) {
        return porTipo.getOrDefault(tipo.toLowerCase(), tarifaDefault);
    }
}
