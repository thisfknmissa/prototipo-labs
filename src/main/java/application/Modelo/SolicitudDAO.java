package application.Modelo;

import application.Modelo.ConexionBD;
import application.Modelo.Docente;
import application.Modelo.Espacio;
import application.Modelo.EstadoSolicitud;
import application.Modelo.RegistroUso;
import application.Modelo.Solicitud;
import application.Modelo.Catalogo;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para la entidad Solicitud de apartado.
 */
public class SolicitudDAO {

    public List<Solicitud> obtenerTodos(Catalogo catalogo) {
        List<Solicitud> lista = new ArrayList<>();
        String sql = "SELECT s.id, s.idEspacio, s.numEmpleadoDocente, s.materia, s.grupo, s.alumnos, " +
                "s.[fecha], s.horaInicio, s.horaFin, s.requerimientos, s.creadaEn, s.estado, s.motivoRechazo, " +
                "u.horaEntrada, u.horaSalida, u.observaciones " +
                "FROM Solicitudes s " +
                "LEFT JOIN RegistrosUso u ON s.id = u.idSolicitud " +
                "ORDER BY s.id ASC";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String idEspacio = rs.getString("idEspacio");
                String numDoc = rs.getString("numEmpleadoDocente");
                Espacio espacio = catalogo.buscarEspacio(idEspacio);
                Docente docente = catalogo.buscarDocente(numDoc);

                if (espacio == null || docente == null) {
                    continue;
                }

                String f = rs.getString("fecha");
                LocalDate fecha = f != null && !f.isBlank() ? LocalDate.parse(f.trim().substring(0, 10)) : LocalDate.now();
                LocalTime ini = LocalTime.parse(rs.getString("horaInicio").trim());
                LocalTime fin = LocalTime.parse(rs.getString("horaFin").trim());

                String ts = rs.getString("creadaEn");
                LocalDateTime creadaEn = ts != null && !ts.isBlank() ? LocalDateTime.parse(ts.trim().replace(' ', 'T')) : LocalDateTime.now();

                EstadoSolicitud estado = parseEstado(rs.getString("estado"));
                String motivo = rs.getString("motivoRechazo");

                RegistroUso uso = null;
                String hEnt = rs.getString("horaEntrada");
                String hSal = rs.getString("horaSalida");
                String obs = rs.getString("observaciones");
                if (hEnt != null || hSal != null || obs != null) {
                    uso = new RegistroUso();
                    if (hEnt != null && !hEnt.isBlank()) uso.setHoraEntrada(LocalTime.parse(hEnt.trim()));
                    if (hSal != null && !hSal.isBlank()) uso.setHoraSalida(LocalTime.parse(hSal.trim()));
                    uso.setObservaciones(obs != null ? obs : "");
                }

                Solicitud s = new Solicitud(
                        rs.getInt("id"),
                        espacio,
                        docente,
                        rs.getString("materia"),
                        rs.getString("grupo"),
                        rs.getInt("alumnos"),
                        fecha,
                        ini,
                        fin,
                        rs.getString("requerimientos"),
                        creadaEn,
                        estado,
                        motivo,
                        uso
                );
                lista.add(s);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener solicitudes: " + e.getMessage());
        }
        return lista;
    }

    public int obtenerSiguienteId() {
        String sql = "SELECT MAX(id) FROM Solicitudes";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int max = rs.getInt(1);
                return max + 1;
            }
        } catch (SQLException e) {
            System.err.println("Error al calcular siguiente ID de solicitud: " + e.getMessage());
        }
        return 1;
    }

    public void insertar(Solicitud s) {
        String sql = "INSERT INTO Solicitudes (id, idEspacio, numEmpleadoDocente, materia, grupo, alumnos, " +
                "[fecha], horaInicio, horaFin, requerimientos, creadaEn, estado, motivoRechazo) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, s.getId());
            ps.setString(2, s.getEspacio().getId());
            ps.setString(3, s.getDocente().getNumEmpleado());
            ps.setString(4, s.getMateria());
            ps.setString(5, s.getGrupo());
            ps.setInt(6, s.getAlumnos());
            ps.setString(7, s.getFecha().toString());
            ps.setString(8, s.getHoraInicio().toString());
            ps.setString(9, s.getHoraFin().toString());
            ps.setString(10, s.getRequerimientos() == null ? "" : s.getRequerimientos());
            ps.setString(11, s.getCreadaEn().toString());
            ps.setString(12, s.getEstado().name());
            ps.setString(13, s.getMotivoRechazo() == null ? "" : s.getMotivoRechazo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar solicitud en base de datos: " + e.getMessage(), e);
        }
    }

    public void actualizarEstado(int id, EstadoSolicitud estado, String motivoRechazo) {
        String sql = "UPDATE Solicitudes SET estado = ?, motivoRechazo = ? WHERE id = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado.name());
            ps.setString(2, motivoRechazo == null ? "" : motivoRechazo);
            ps.setInt(3, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar estado de solicitud #" + id + ": " + e.getMessage(), e);
        }
    }

    public void eliminar(int id) {
        String sql = "DELETE FROM Solicitudes WHERE id = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar solicitud: " + e.getMessage(), e);
        }
    }

    private static EstadoSolicitud parseEstado(String s) {
        if (s == null) return EstadoSolicitud.PENDIENTE;
        try {
            return EstadoSolicitud.valueOf(s.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            for (EstadoSolicitud est : EstadoSolicitud.values()) {
                if (est.toString().equalsIgnoreCase(s.trim())) return est;
            }
            return EstadoSolicitud.PENDIENTE;
        }
    }
}
