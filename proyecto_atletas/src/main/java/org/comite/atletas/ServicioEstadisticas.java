
package org.comite.atletas;

import java.util.*;
import java.util.stream.Collectors;

// Calcula estadisticas
public class ServicioEstadisticas {
    public static OptionalDouble promedio(List<Entrenamiento> lista) {
        return lista.stream().mapToDouble(Entrenamiento::getValor).average();
    }
    public static OptionalDouble mejor(List<Entrenamiento> lista, boolean menorEsMejor) {
        return menorEsMejor
                ? lista.stream().mapToDouble(Entrenamiento::getValor).min()
                : lista.stream().mapToDouble(Entrenamiento::getValor).max();
    }
    public static Map<String, List<Entrenamiento>> porUbicacion(List<Entrenamiento> lista) {
        return lista.stream().collect(Collectors.groupingBy(Entrenamiento::getUbicacion));
    }
}
