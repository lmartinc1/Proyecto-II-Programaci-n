package org.comite.atletas;

import java.nio.file.Path;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

public class ServicioPlanilla {
    private final Configuracion cfg;
    private final RepositorioSueldos repoSueldos;
    private final RepositorioTarifas repoTarifas;

    public ServicioPlanilla(Configuracion cfg) {
        this.cfg = cfg;
        this.repoSueldos = new RepositorioSueldos(Path.of("data","sueldos.csv"));
        this.repoTarifas = new RepositorioTarifas(Path.of("data","tarifas_entrenos.csv"));
    }

    public List<PlanillaItem> generar(YearMonth ym, List<Atleta> atletas, List<Entrenamiento> todos) {
        var fechaPago = CalendarioPago.fechaPagoMensual(ym, cfg.diaPago(), cfg.ajustarFinSemana());
        List<PlanillaItem> r = new ArrayList<>();

        for (Atleta a : atletas) {
            var delAtleta = todos.stream()
                    .filter(e -> e.getIdAtleta() == a.getId())
                    .sorted(Comparator.comparing(Entrenamiento::getFecha))
                    .collect(Collectors.toList());

            var delMes = delAtleta.stream()
                    .filter(e -> YearMonth.from(e.getFecha()).equals(ym))
                    .collect(Collectors.toList());

            double sueldoBase = repoSueldos.sueldoBase(a.getId());

            // Pago por entrenamientos según tipo
            double pagoEntrenos = 0.0;
            for (var e : delMes) {
                double tarifa = repoTarifas.tarifa(e.getTipo(), cfg.tarifaEntrenamiento());
                pagoEntrenos += tarifa;
            }

            long extranjeros = delMes.stream().filter(e -> "internacional".equalsIgnoreCase(e.getUbicacion())).count();
            double bExtranjero = extranjeros * cfg.bonoExtranjero();

            // Mejor marca: compara mejor del mes vs mejor histórico anterior
            boolean menorEsMejor = delAtleta.stream()
                    .filter(e -> e.getTipo().toLowerCase().contains("tiempo"))
                    .count() >= Math.max(1, delAtleta.size()/2);

            double mejorHistoricoAntes = mejorHistoricoAntesDe(delAtleta, ym, menorEsMejor);
            double mejorDelMes = mejorEn(delMes, menorEsMejor);
            boolean supero = (!Double.isNaN(mejorDelMes) && !Double.isNaN(mejorHistoricoAntes))
                    ? (menorEsMejor ? (mejorDelMes < mejorHistoricoAntes) : (mejorDelMes > mejorHistoricoAntes))
                    : false;

            double bMejor = supero ? cfg.bonoMejorMarca() : 0.0;

            double total = sueldoBase + pagoEntrenos + bExtranjero + bMejor;

            r.add(new PlanillaItem(
                    a.getId(), a.getNombre(), ym.toString(),
                    delMes.size(), sueldoBase + pagoEntrenos, // base = sueldo + entrenos
                    bExtranjero, bMejor, total, fechaPago));
        }
        return r;
    }

    private double mejorHistoricoAntesDe(List<Entrenamiento> delAtleta, YearMonth ym, boolean menorEsMejor) {
        var antes = delAtleta.stream()
                .filter(e -> YearMonth.from(e.getFecha()).isBefore(ym))
                .collect(Collectors.toList());
        return mejorEn(antes, menorEsMejor);
    }

    private double mejorEn(List<Entrenamiento> lista, boolean menorEsMejor) {
        if (lista.isEmpty()) return Double.NaN;
        return menorEsMejor
                ? lista.stream().mapToDouble(Entrenamiento::getValor).min().orElse(Double.NaN)
                : lista.stream().mapToDouble(Entrenamiento::getValor).max().orElse(Double.NaN);
    }
}
