package application.Modelo;

import application.Modelo.ConexionBD;
import application.Modelo.Bloqueo;
import application.Modelo.Espacio;
import application.Modelo.Catalogo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para la entidad Bloqueo.
 */
public class BloqueoDAO {

    public List<Bloqueo> obtenerTodos(Catalogo catalogo) {
        List<Bloqueo> lista = new ArrayList<>();
        String sql = "SELECT id, idEspacio, [fecha], horaInicio, horaFin, motivo FROM Bloqueos ORDER BY id ASC";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String idEspacio = rs.getString("idEspacio");
                Espacio espacio = catalogo.buscarEspacio(idEspacio);
                if (espacio == null) {
                    continue;
                }
                String f = rs.getString("fecha");
                LocalDate fecha = f != null && !f.isBlank() ? LocalDate.parse(f.trim().substring(0, 10)) : LocalDate.now();
                LocalTime ini = LocalTime.parse(rs.getString("horaInicio").trim());
                LocalTime fin = LocalTime.parse(rs.getString("horaFin").trim());
                lista.add(new Bloqueo(
                        rs.getInt("id"),
                        espacio,
                        fecha,
                        ini,
                        fin,
                        rs.getString("motivo")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener bloqueos: " + e.getMessage());
        }
        return lista;
    }

    public int obtenerSiguienteId() {
        String sql = "SELECT MAX(id) FROM Bloqueos";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int max = rs.getInt(1);
                return max + 1;
            }
        } catch (SQLException e) {
            System.err.println("Error al calcular siguiente ID de bloqueo: " + e.getMessage());
        }
        return 1;
    }

    public void insertar(Bloqueo b) {
        String sql = "INSERT INTO Bloqueos (id, idEspacio, [fecha], horaInicio, horaFin, motivo) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, b.getId());
            ps.setString(2, b.getEspacio().getId());
            ps.setString(3, b.getFecha().toString());
            ps.setString(4, b.getHoraInicio().toString());
            ps.setString(5, b.getHoraFin().toString());
            ps.setString(6, b.getMotivo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar bloqueo en la base de datos: " + e.getMessage(), e);
        }
    }

    public void eliminar(int id) {
        String sql = "DELETE FROM Bloqueos WHERE id = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar bloqueo: " + e.getMessage(), e);
        }
    }
}
