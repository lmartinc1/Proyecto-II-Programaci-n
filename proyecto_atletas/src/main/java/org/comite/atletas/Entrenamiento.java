
package org.comite.atletas;

import java.time.LocalDate;

// Datos del entrenamiento
public class Entrenamiento {
    private int id;
    private int idAtleta;
    private LocalDate fecha;
    private String tipo;
    private double valor;
    private String ubicacion;
    private String pais;

    public Entrenamiento(int id, int idAtleta, LocalDate fecha, String tipo, double valor, String ubicacion, String pais) {
        this.id = id;
        this.idAtleta = idAtleta;
        this.fecha = fecha;
        this.tipo = tipo;
        this.valor = valor;
        this.ubicacion = ubicacion;
        this.pais = pais;
    }

    public int getId() { return id; }
    public int getIdAtleta() { return idAtleta; }
    public LocalDate getFecha() { return fecha; }
    public String getTipo() { return tipo; }
    public double getValor() { return valor; }
    public String getUbicacion() { return ubicacion; }
    public String getPais() { return pais; }
}
