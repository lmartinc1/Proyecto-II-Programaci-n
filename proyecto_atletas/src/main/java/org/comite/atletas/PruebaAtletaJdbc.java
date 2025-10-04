package org.comite.atletas;

import java.time.LocalDate;

// Prueba repositorio jdbc de atletas
public class PruebaAtletaJdbc {
    public static void main(String[] args) {
        System.out.println("Probando repositorio JDBC de atletas...");
        RepositorioAtletaJdbc repo = new RepositorioAtletaJdbc();

        // Inserta uno de prueba
        var a = repo.insertar(
                "Prueba JDBC",
                20,
                "atletismo",
                "Guatemala",
                "Guatemalteca",
                LocalDate.now()
        );
        if (a == null) {
            System.out.println("No se pudo insertar (revisa config.properties y la BD).");
        } else {
            System.out.println("Insertado id: " + a.getId());
        }

        // Lista todo
        for (Atleta x : repo.listar()) {
            System.out.printf("%d | %s | %d | %s | %s | %s | %s%n",
                    x.getId(), x.getNombre(), x.getEdad(), x.getDisciplina(),
                    x.getDepartamento(), x.getNacionalidad(), x.getFechaIngreso());
        }
    }
}
