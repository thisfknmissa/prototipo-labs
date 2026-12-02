package application.Modelo;

import application.Modelo.ConexionBD;
import application.Modelo.Espacio;
import application.Modelo.TipoEspacio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para la entidad Espacio (laboratorios, salones, otros).
 */
public class EspacioDAO {

    public List<Espacio> obtenerTodos() {
        List<Espacio> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, tipo, ubicacion, capacidad, equipamiento, responsable, activo FROM Espacios ORDER BY ubicacion ASC, id ASC";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TipoEspacio tipo = parseTipo(rs.getString("tipo"));
                lista.add(new Espacio(
                        rs.getString("id"),
                        rs.getString("nombre"),
                        tipo,
                        rs.getString("ubicacion"),
                        rs.getInt("capacidad"),
                        rs.getString("equipamiento"),
                        rs.getString("responsable"),
                        rs.getBoolean("activo")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener espacios: " + e.getMessage());
        }
        return lista;
    }

    public Espacio obtenerPorId(String id) {
        String sql = "SELECT id, nombre, tipo, ubicacion, capacidad, equipamiento, responsable, activo FROM Espacios WHERE id = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TipoEspacio tipo = parseTipo(rs.getString("tipo"));
                    return new Espacio(
                            rs.getString("id"),
                            rs.getString("nombre"),
                            tipo,
                            rs.getString("ubicacion"),
                            rs.getInt("capacidad"),
                            rs.getString("equipamiento"),
                            rs.getString("responsable"),
                            rs.getBoolean("activo")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener espacio por ID: " + e.getMessage());
        }
        return null;
    }

    public boolean existe(String id) {
        String sql = "SELECT COUNT(*) FROM Espacios WHERE id = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar existencia de espacio: " + e.getMessage());
        }
        return false;
    }

    public void insertar(Espacio e) {
        String sql = "INSERT INTO Espacios (id, nombre, tipo, ubicacion, capacidad, equipamiento, responsable, activo) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getId());
            ps.setString(2, e.getNombre());
            ps.setString(3, e.getTipo().name());
            ps.setString(4, e.getUbicacion());
            ps.setInt(5, e.getCapacidad());
            ps.setString(6, e.getEquipamiento() == null ? "" : e.getEquipamiento());
            ps.setString(7, e.getResponsable() == null ? "" : e.getResponsable());
            ps.setBoolean(8, e.isActivo());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Error al insertar espacio en la base de datos: " + ex.getMessage(), ex);
        }
    }

    public void actualizarActivo(String id, boolean activo) {
        String sql = "UPDATE Espacios SET activo = ? WHERE id = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, activo);
            ps.setString(2, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Error al actualizar estado activo del espacio: " + ex.getMessage(), ex);
        }
    }

    public void eliminar(String id) {
        String sql = "DELETE FROM Espacios WHERE id = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Error al eliminar espacio: " + ex.getMessage(), ex);
        }
    }

    private static TipoEspacio parseTipo(String s) {
        if (s == null) return TipoEspacio.LABORATORIO;
        try {
            return TipoEspacio.valueOf(s.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            for (TipoEspacio t : TipoEspacio.values()) {
                if (t.toString().equalsIgnoreCase(s.trim())) return t;
            }
            return TipoEspacio.LABORATORIO;
        }
    }
}
