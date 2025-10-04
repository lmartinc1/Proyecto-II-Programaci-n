
package org.comite.atletas;

import java.time.LocalDate;

// Linea de planilla
public class PlanillaItem {
    private final int idAtleta;
    private final String nombre;
    private final String mes;
    private final int entrenamientos;
    private final double base;
    private final double bonoExtranjero;
    private final double bonoMejorMarca;
    private final double total;
    private final LocalDate fechaPago;

    public PlanillaItem(int idAtleta, String nombre, String mes, int entrenamientos,
                        double base, double bonoExtranjero, double bonoMejorMarca,
                        double total, LocalDate fechaPago) {
        this.idAtleta = idAtleta;
        this.nombre = nombre;
        this.mes = mes;
        this.entrenamientos = entrenamientos;
        this.base = base;
        this.bonoExtranjero = bonoExtranjero;
        this.bonoMejorMarca = bonoMejorMarca;
        this.total = total;
        this.fechaPago = fechaPago;
    }

    public int getIdAtleta() { return idAtleta; }
    public String getNombre() { return nombre; }
    public String getMes() { return mes; }
    public int getEntrenamientos() { return entrenamientos; }
    public double getBase() { return base; }
    public double getBonoExtranjero() { return bonoExtranjero; }
    public double getBonoMejorMarca() { return bonoMejorMarca; }
    public double getTotal() { return total; }
    public LocalDate getFechaPago() { return fechaPago; }
}
