package org.comite.atletas;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Maneja backups JSON simples
public class BackupJson {

    // Exporta atletas y entrenamientos
    public static void exportar(List<Atleta> atletas, List<Entrenamiento> entrenos) {
        try {
            Files.createDirectories(Path.of("export"));
            // Atletas
            try (BufferedWriter bw = Files.newBufferedWriter(Path.of("export","atletas.json"), StandardCharsets.UTF_8)) {
                bw.write("[");
                for (int i=0;i<atletas.size();i++) {
                    Atleta a = atletas.get(i);
                    bw.write(String.format(
                            "{\"id\":%d,\"nombre\":\"%s\",\"edad\":%d,\"disciplina\":\"%s\",\"departamento\":\"%s\",\"nacionalidad\":\"%s\",\"fechaIngreso\":\"%s\"}",
                            a.getId(), escape(a.getNombre()), a.getEdad(), escape(a.getDisciplina()),
                            escape(a.getDepartamento()), escape(a.getNacionalidad()), a.getFechaIngreso().toString()
                    ));
                    if (i < atletas.size()-1) bw.write(",");
                }
                bw.write("]");
            }
            // Entrenamientos
            try (BufferedWriter bw = Files.newBufferedWriter(Path.of("export","entrenamientos.json"), StandardCharsets.UTF_8)) {
                bw.write("[");
                for (int i=0;i<entrenos.size();i++) {
                    Entrenamiento e = entrenos.get(i);
                    bw.write(String.format(
                            "{\"id\":%d,\"idAtleta\":%d,\"fecha\":\"%s\",\"tipo\":\"%s\",\"valor\":%s,\"ubicacion\":\"%s\",\"pais\":\"%s\"}",
                            e.getId(), e.getIdAtleta(), e.getFecha().toString(), escape(e.getTipo()),
                            String.valueOf(e.getValor()), escape(e.getUbicacion()), e.getPais()==null? "" : escape(e.getPais())
                    ));
                    if (i < entrenos.size()-1) bw.write(",");
                }
                bw.write("]");
            }
            System.out.println("Backup JSON exportado en carpeta export/");
        } catch (IOException ex) {
            System.out.println("Error al exportar JSON: " + ex.getMessage());
        }
    }

    // Importa atletas desde export/atletas.json
    public static List<Atleta> importarAtletas() {
        Path f = Path.of("export","atletas.json");
        List<Atleta> res = new ArrayList<>();
        if (!Files.exists(f)) return res;
        try {
            String txt = Files.readString(f, StandardCharsets.UTF_8).trim();
            if (txt.length() < 2) return res;
            // Parser simple por registros { ... } separados por coma
            String cuerpo = txt.substring(1, txt.length()-1).trim();
            if (cuerpo.isEmpty()) return res;
            String[] objs = dividirObjetos(cuerpo);
            for (String o : objs) {
                int id = leerInt(o, "\"id\":", 0);
                String nombre = leerStr(o, "\"nombre\":\"", "");
                int edad = leerInt(o, "\"edad\":", 0);
                String disciplina = leerStr(o, "\"disciplina\":\"", "");
                String departamento = leerStr(o, "\"departamento\":\"", "");
                String nacionalidad = leerStr(o, "\"nacionalidad\":\"", "");
                String fecha = leerStr(o, "\"fechaIngreso\":\"", "2000-01-01");
                res.add(new Atleta(id, nombre, edad, disciplina, departamento, nacionalidad, LocalDate.parse(fecha)));
            }
        } catch (Exception ex) {
            System.out.println("Error al importar atletas JSON: " + ex.getMessage());
        }
        return res;
    }

    // Importa entrenamientos desde export/entrenamientos.json
    public static List<Entrenamiento> importarEntrenamientos() {
        Path f = Path.of("export","entrenamientos.json");
        List<Entrenamiento> res = new ArrayList<>();
        if (!Files.exists(f)) return res;
        try {
            String txt = Files.readString(f, StandardCharsets.UTF_8).trim();
            if (txt.length() < 2) return res;
            String cuerpo = txt.substring(1, txt.length()-1).trim();
            if (cuerpo.isEmpty()) return res;
            String[] objs = dividirObjetos(cuerpo);
            for (String o : objs) {
                int id = leerInt(o, "\"id\":", 0);
                int idAtleta = leerInt(o, "\"idAtleta\":", 0);
                String fecha = leerStr(o, "\"fecha\":\"", "2000-01-01");
                String tipo = leerStr(o, "\"tipo\":\"", "");
                double valor = leerDouble(o, "\"valor\":", 0.0);
                String ubicacion = leerStr(o, "\"ubicacion\":\"", "");
                String pais = leerStr(o, "\"pais\":\"", "");
                res.add(new Entrenamiento(id, idAtleta, LocalDate.parse(fecha), tipo, valor, ubicacion, pais));
            }
        } catch (Exception ex) {
            System.out.println("Error al importar entrenamientos JSON: " + ex.getMessage());
        }
        return res;
    }

    // Utilidades internas simples
    private static String escape(String s) { return s.replace("\\","\\\\").replace("\"","\\\""); }
    private static String[] dividirObjetos(String cuerpo) {
        // Divide por objetos { ... } de primer nivel
        List<String> out = new ArrayList<>();
        int nivel = 0, ini = -1;
        for (int i=0;i<cuerpo.length();i++) {
            char c = cuerpo.charAt(i);
            if (c=='{') { if (nivel==0) ini = i; nivel++; }
            if (c=='}') { nivel--; if (nivel==0 && ini>=0) { out.add(cuerpo.substring(ini, i+1)); ini=-1; } }
        }
        return out.toArray(new String[0]);
    }
    private static String leerStr(String o, String key, String def) {
        int i = o.indexOf(key); if (i<0) return def;
        i += key.length();
        int j = o.indexOf("\"", i); if (j<0) return def;
        return o.substring(i, j).replace("\\\"","\"").replace("\\\\","\\");
    }
    private static int leerInt(String o, String key, int def) {
        int i = o.indexOf(key); if (i<0) return def;
        i += key.length();
        int j = finNumero(o, i);
        try { return Integer.parseInt(o.substring(i, j)); } catch (Exception e) { return def; }
    }
    private static double leerDouble(String o, String key, double def) {
        int i = o.indexOf(key); if (i<0) return def;
        i += key.length();
        int j = finNumero(o, i);
        try { return Double.parseDouble(o.substring(i, j)); } catch (Exception e) { return def; }
    }
    private static int finNumero(String o, int i) {
        while (i < o.length() && "0123456789.-".indexOf(o.charAt(i))>=0) i++;
        return i;
    }
}
