package org.comite.atletas;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Maneja atletas en bd
public class RepositorioAtletaJdbc {

    // Lista todos
    public List<Atleta> listar() {
        List<Atleta> r = new ArrayList<>();
        String sql = "SELECT id, nombre, edad, disciplina, departamento, nacionalidad, fecha_ingreso FROM atletas ORDER BY id";
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                r.add(new Atleta(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getInt("edad"),
                        rs.getString("disciplina"),
                        rs.getString("departamento"),
                        rs.getString("nacionalidad"),
                        rs.getDate("fecha_ingreso").toLocalDate()
                ));
            }
        } catch (Exception e) {
            System.out.println("Error listar atletas bd: " + e.getMessage());
        }
        return r;
    }

    // Inserta y devuelve el atleta con id asignado
    public Atleta insertar(String nombre, int edad, String disciplina, String departamento, String nacionalidad, LocalDate fechaIngreso) {
        String sql = "INSERT INTO atletas(nombre, edad, disciplina, departamento, nacionalidad, fecha_ingreso) VALUES(?,?,?,?,?,?)";
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre);
            ps.setInt(2, edad);
            ps.setString(3, disciplina);
            ps.setString(4, departamento);
            ps.setString(5, nacionalidad);
            ps.setDate(6, java.sql.Date.valueOf(fechaIngreso));
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) {
                    int id = k.getInt(1);
                    return new Atleta(id, nombre, edad, disciplina, departamento, nacionalidad, fechaIngreso);
                }
            }
        } catch (Exception e) {
            System.out.println("Error insertar atleta bd: " + e.getMessage());
        }
        return null;
    }
}
