
package org.comite.atletas;

import java.time.*;

// Calcula fecha de pago
public class CalendarioPago {
    public static LocalDate fechaPagoMensual(YearMonth ym, String diaPago, boolean ajustarFinSemana) {
        LocalDate fecha;
        if ("FIN_DE_MES".equalsIgnoreCase(diaPago)) {
            fecha = ym.atEndOfMonth();
        } else {
            int dia = Math.max(1, Math.min(28, parseIntSafe(diaPago, 28)));
            fecha = ym.atDay(dia);
        }
        if (ajustarFinSemana) {
            DayOfWeek dw = fecha.getDayOfWeek();
            if (dw == DayOfWeek.SATURDAY) fecha = fecha.minusDays(1);
            else if (dw == DayOfWeek.SUNDAY) fecha = fecha.minusDays(2);
        }
        return fecha;
    }
    private static int parseIntSafe(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
    }
}
