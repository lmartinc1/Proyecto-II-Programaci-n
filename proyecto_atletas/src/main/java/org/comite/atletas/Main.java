package org.comite.atletas;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.OptionalDouble;
import java.util.Scanner;

// Aplicacion de consola
public class Main {
    private static final Path RUTA_ATLETAS = Path.of("data","atletas.csv");
    private static final Path RUTA_ENTRENAMIENTOS = Path.of("data","entrenamientos.csv");

    public static void main(String[] args) {
        // Crea servicios principales
        ServicioAtleta sa = new ServicioAtleta(RUTA_ATLETAS);
        ServicioEntrenamiento se = new ServicioEntrenamiento(RUTA_ENTRENAMIENTOS);
        Scanner in = new Scanner(System.in);

        while (true) {
            // Muestra menu
            System.out.println("=== Sistema de Atletas ===");
            System.out.println("1) Registrar atleta");
            System.out.println("2) Listar atletas");
            System.out.println("3) Registrar entrenamiento");
            System.out.println("4) Ver estadisticas de un atleta");
            System.out.println("5) Generar planilla del mes");
            System.out.println("6) Exportar reportes y backup JSON");
            System.out.println("7) Importar backup JSON");
            System.out.println("0) Salir");
            System.out.print("Opcion: ");
            String op = in.nextLine().trim();

            switch (op) {
                case "1": registrarAtleta(in, sa); break;
                case "2": listarAtletas(sa); break;
                case "3": registrarEntrenamiento(in, se, sa); break;
                case "4": verEstadisticas(in, se); break;
                case "5": generarPlanilla(in, se, sa); break;
                case "6": exportar(sa, se); break;
                case "7": importarBackup(); break;
                case "0": System.out.println("Adios"); return;
                default: System.out.println("Opcion invalida");
            }
            System.out.println();
        }
    }

    // Registra un atleta
    private static void registrarAtleta(Scanner in, ServicioAtleta sa) {
        System.out.print("Nombre: ");
        String nombre = in.nextLine().trim();
        System.out.print("Edad: ");
        int edad = Integer.parseInt(in.nextLine().trim());
        System.out.print("Disciplina: ");
        String disciplina = in.nextLine().trim();
        System.out.print("Departamento: ");
        String departamento = in.nextLine().trim();
        System.out.print("Nacionalidad: ");
        String nacionalidad = in.nextLine().trim();
        System.out.print("Fecha ingreso (AAAA-MM-DD): ");
        LocalDate fecha = LocalDate.parse(in.nextLine().trim());
        Atleta a = sa.registrar(nombre, edad, disciplina, departamento, nacionalidad, fecha);
        System.out.println("Atleta registrado: " + a.getId());
    }

    // Lista atletas
    private static void listarAtletas(ServicioAtleta sa) {
        for (Atleta a : sa.listar()) {
            System.out.printf("%d | %s | %d | %s | %s | %s | %s%n",
                    a.getId(), a.getNombre(), a.getEdad(), a.getDisciplina(),
                    a.getDepartamento(), a.getNacionalidad(), a.getFechaIngreso());
        }
    }

    // Registra un entrenamiento
    private static void registrarEntrenamiento(Scanner in, ServicioEntrenamiento se, ServicioAtleta sa) {
        System.out.print("Id atleta: ");
        int idAtleta = Integer.parseInt(in.nextLine().trim());
        System.out.print("Fecha (AAAA-MM-DD): ");
        LocalDate fecha = LocalDate.parse(in.nextLine().trim());
        System.out.print("Tipo entrenamiento: ");
        String tipo = in.nextLine().trim();
        System.out.print("Valor: ");
        double valor = Double.parseDouble(in.nextLine().trim());
        System.out.print("Ubicacion (nacional/internacional): ");
        String ubicacion = in.nextLine().trim();
        String pais = "";
        if ("internacional".equalsIgnoreCase(ubicacion)) {
            System.out.print("Pais: ");
            pais = in.nextLine().trim();
        }
        var e = se.registrar(idAtleta, fecha, tipo, valor, ubicacion, pais);
        System.out.println("Entrenamiento registrado: " + e.getId());
    }

    // Muestra estadisticas
    private static void verEstadisticas(Scanner in, ServicioEntrenamiento se) {
        System.out.print("Id atleta: ");
        int idAtleta = Integer.parseInt(in.nextLine().trim());
        List<Entrenamiento> lista = se.listarPorAtleta(idAtleta);
        if (lista.isEmpty()) {
            System.out.println("Sin datos");
            return;
        }
        boolean menorEsMejor = esTipoTiempo(lista);
        OptionalDouble prom = ServicioEstadisticas.promedio(lista);
        OptionalDouble mejor = ServicioEstadisticas.mejor(lista, menorEsMejor);

        System.out.println("Historial:");
        for (Entrenamiento e : lista) {
            System.out.printf("%s | %s | %.2f | %s | %s%n",
                    e.getFecha(), e.getTipo(), e.getValor(), e.getUbicacion(), e.getPais());
        }
        System.out.println("Promedio: " + (prom.isPresent() ? String.format("%.2f", prom.getAsDouble()) : "N/A"));
        System.out.println("Mejor marca: " + (mejor.isPresent() ? String.format("%.2f", mejor.getAsDouble()) : "N/A"));
        long nNac = lista.stream().filter(e -> "nacional".equalsIgnoreCase(e.getUbicacion())).count();
        long nInt = lista.stream().filter(e -> "internacional".equalsIgnoreCase(e.getUbicacion())).count();
        System.out.printf("Nacional: %d | Internacional: %d%n", nNac, nInt);
    }

    // Determina si el tipo principal es tiempo
    private static boolean esTipoTiempo(List<Entrenamiento> lista) {
        long tiempos = lista.stream().filter(e -> e.getTipo().toLowerCase().contains("tiempo")).count();
        return tiempos >= Math.max(1, lista.size() / 2);
    }

    // Genera planilla
    private static void generarPlanilla(Scanner in, ServicioEntrenamiento se, ServicioAtleta sa) {
        System.out.print("Mes (AAAA-MM): ");
        YearMonth ym = YearMonth.parse(in.nextLine().trim());
        Configuracion cfg = new Configuracion();
        ServicioPlanilla sp = new ServicioPlanilla(cfg);
        var items = sp.generar(ym, sa.listar(), se.listarTodos());

        // Aviso cuando no hay entrenamientos en el mes
        if (items.stream().allMatch(i -> i.getEntrenamientos() == 0)) {
            System.out.println("Aviso: No hay entrenamientos en " + ym + ". Se paga solo sueldo base (si existe).");
        }

        ExportadorPlanilla.exportarCsv(Path.of("export","planilla_" + ym + ".csv"), items);
        var fechaPago = CalendarioPago.fechaPagoMensual(ym, cfg.diaPago(), cfg.ajustarFinSemana());
        System.out.println("Planilla generada en export/planilla_" + ym + ".csv");
        System.out.println("Fecha de pago: " + fechaPago);
        for (var i : items) {
            System.out.printf("%d | %s | Entrenamientos: %d | Total: Q%.2f%n",
                    i.getIdAtleta(), i.getNombre(), i.getEntrenamientos(), i.getTotal());
        }
    }

    // Exporta csv y json
    private static void exportar(ServicioAtleta sa, ServicioEntrenamiento se) {
        List<Entrenamiento> todos = se.listarTodos();
        Reportes.exportarCsvEstadisticas(Path.of("export","estadisticas.csv"), todos);
        BackupJson.exportar(sa.listar(), todos);
        System.out.println("Exportado csv y json en carpeta export");
    }

    // Importa desde backup json
    private static void importarBackup() {
        var atletas = BackupJson.importarAtletas();
        var entrenos = BackupJson.importarEntrenamientos();
        var repoA = new RepositorioAtletaCsv(RUTA_ATLETAS);
        var repoE = new RepositorioEntrenamientoCsv(RUTA_ENTRENAMIENTOS);
        repoA.guardar(atletas);
        repoE.guardar(entrenos);
        System.out.println("Importacion JSON completada. Revisa carpeta data");
    }
}
