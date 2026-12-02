package application.Modelo;

import application.Modelo.ConexionBD;
import application.Modelo.RegistroUso;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;

/**
 * Data Access Object para los registros de bitácora de uso de laboratorios.
 */
public class RegistroUsoDAO {

    public RegistroUso obtenerPorSolicitud(int idSolicitud) {
        String sql = "SELECT idSolicitud, horaEntrada, horaSalida, observaciones FROM RegistrosUso WHERE idSolicitud = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idSolicitud);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    RegistroUso uso = new RegistroUso();
                    String hEnt = rs.getString("horaEntrada");
                    if (hEnt != null && !hEnt.isBlank()) {
                        uso.setHoraEntrada(LocalTime.parse(hEnt.trim()));
                    }
                    String hSal = rs.getString("horaSalida");
                    if (hSal != null && !hSal.isBlank()) {
                        uso.setHoraSalida(LocalTime.parse(hSal.trim()));
                    }
                    uso.setObservaciones(rs.getString("observaciones"));
                    return uso;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener registro de uso para solicitud #" + idSolicitud + ": " + e.getMessage());
        }
        return null;
    }

    public boolean existe(int idSolicitud) {
        String sql = "SELECT COUNT(*) FROM RegistrosUso WHERE idSolicitud = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idSolicitud);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar existencia de registro de uso: " + e.getMessage());
        }
        return false;
    }

    public void guardarOActualizar(int idSolicitud, RegistroUso uso) {
        if (uso == null) return;
        if (existe(idSolicitud)) {
            actualizar(idSolicitud, uso);
        } else {
            insertar(idSolicitud, uso);
        }
    }

    private void insertar(int idSolicitud, RegistroUso uso) {
        String sql = "INSERT INTO RegistrosUso (idSolicitud, horaEntrada, horaSalida, observaciones) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idSolicitud);
            ps.setString(2, uso.getHoraEntrada() != null ? uso.getHoraEntrada().toString() : null);
            ps.setString(3, uso.getHoraSalida() != null ? uso.getHoraSalida().toString() : null);
            ps.setString(4, uso.getObservaciones() != null ? uso.getObservaciones() : "");
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar registro de uso: " + e.getMessage(), e);
        }
    }

    private void actualizar(int idSolicitud, RegistroUso uso) {
        String sql = "UPDATE RegistrosUso SET horaEntrada = ?, horaSalida = ?, observaciones = ? WHERE idSolicitud = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, uso.getHoraEntrada() != null ? uso.getHoraEntrada().toString() : null);
            ps.setString(2, uso.getHoraSalida() != null ? uso.getHoraSalida().toString() : null);
            ps.setString(3, uso.getObservaciones() != null ? uso.getObservaciones() : "");
            ps.setInt(4, idSolicitud);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar registro de uso: " + e.getMessage(), e);
        }
    }

    public void eliminar(int idSolicitud) {
        String sql = "DELETE FROM RegistrosUso WHERE idSolicitud = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idSolicitud);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar registro de uso: " + e.getMessage(), e);
        }
    }
}
