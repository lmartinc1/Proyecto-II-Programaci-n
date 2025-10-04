package org.comite.atletas;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Properties;

// Lee configuracion
public class Configuracion {
    private final Properties p = new Properties();

    public Configuracion() {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                Configuracion.class.getResourceAsStream("/config.properties")))) {
            p.load(br);
        } catch (IOException e) {
            System.out.println("No se pudo leer config.properties: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error cargando configuracion: " + e.getMessage());
        }
    }

    // Modo de almacenamiento
    public String modo() { return p.getProperty("modo.almacenamiento", "csv").trim(); }

    // JDBC
    public String jdbcUrl()      { return p.getProperty("jdbc.url", "jdbc:mariadb://127.0.0.1:3306/atletas_db").trim(); }
    public String jdbcUsuario()  { return p.getProperty("jdbc.usuario", "root").trim(); }
    public String jdbcClave()    { return p.getProperty("jdbc.clave", "").trim(); }

    // Planilla
    public double tarifaEntrenamiento() { return getDouble("tarifa.entrenamiento", 10.0); }
    public double bonoExtranjero()      { return getDouble("bono.extranjero", 25.0); }
    public double bonoMejorMarca()      { return getDouble("bono.mejor_marca", 50.0); }
    public String diaPago()             { return p.getProperty("dia.pago", "FIN_DE_MES").trim(); }
    public boolean ajustarFinSemana()   { return getBoolean("ajustar.fin.semana", true); }

    // Util
    private double getDouble(String k, double def) {
        try { return Double.parseDouble(p.getProperty(k, String.valueOf(def)).trim()); }
        catch (Exception e) { return def; }
    }
    private boolean getBoolean(String k, boolean def) {
        String v = p.getProperty(k);
        if (v == null) return def;
        return "true".equalsIgnoreCase(v.trim()) || "1".equals(v.trim());
    }
}
