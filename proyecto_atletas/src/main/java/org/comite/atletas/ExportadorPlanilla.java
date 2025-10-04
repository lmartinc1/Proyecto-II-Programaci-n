
package org.comite.atletas;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;

// Exporta planilla
public class ExportadorPlanilla {
    public static void exportarCsv(Path archivo, List<PlanillaItem> items) {
        try {
            Files.createDirectories(archivo.getParent());
            try (BufferedWriter bw = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
                bw.write("id_atleta,nombre,mes,entrenamientos,base,bono_extranjero,bono_mejor_marca,total,fecha_pago");
                bw.newLine();
                for (PlanillaItem i : items) {
                    bw.write(String.join(",",
                            String.valueOf(i.getIdAtleta()),
                            i.getNombre().replace(","," "),
                            i.getMes(),
                            String.format("%.2f", i.getBase()),
                            String.format("%.2f", i.getBonoExtranjero()),
                            String.format("%.2f", i.getBonoMejorMarca()),
                            String.format("%.2f", i.getTotal()),
                            i.getFechaPago().toString()
                    ));
                    bw.newLine();
                }
            }
        } catch (IOException e) { /* Error de io controlado */ }
    }
}
