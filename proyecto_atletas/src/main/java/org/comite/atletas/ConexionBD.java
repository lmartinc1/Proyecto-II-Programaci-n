package org.comite.atletas;

import java.sql.Connection;
import java.sql.DriverManager;

// Crea conexiones a la bd
public class ConexionBD {
    public static Connection abrir() throws Exception {
        Configuracion cfg = new Configuracion();

        // Registra el driver de MariaDB
        Class.forName("org.mariadb.jdbc.Driver");

        return DriverManager.getConnection(
                cfg.jdbcUrl(),
                cfg.jdbcUsuario(),
                cfg.jdbcClave()
        );
    }
}
