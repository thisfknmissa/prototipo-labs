package application.Modelo;

import application.Modelo.ConexionBD;
import application.Modelo.Docente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para la entidad Docente.
 */
public class DocenteDAO {

    public List<Docente> obtenerTodos() {
        List<Docente> lista = new ArrayList<>();
        String sql = "SELECT numEmpleado, nombre, correo FROM Docentes ORDER BY nombre ASC";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Docente(
                        rs.getString("numEmpleado"),
                        rs.getString("nombre"),
                        rs.getString("correo")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener docentes: " + e.getMessage());
        }
        return lista;
    }

    public Docente obtenerPorNumEmpleado(String numEmpleado) {
        String sql = "SELECT numEmpleado, nombre, correo FROM Docentes WHERE numEmpleado = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, numEmpleado);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Docente(
                            rs.getString("numEmpleado"),
                            rs.getString("nombre"),
                            rs.getString("correo")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar docente por numEmpleado: " + e.getMessage());
        }
        return null;
    }

    public boolean existe(String numEmpleado) {
        String sql = "SELECT COUNT(*) FROM Docentes WHERE numEmpleado = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, numEmpleado);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar existencia de docente: " + e.getMessage());
        }
        return false;
    }

    public void insertar(Docente d) {
        String sql = "INSERT INTO Docentes (numEmpleado, nombre, correo) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, d.getNumEmpleado());
            ps.setString(2, d.getNombre());
            ps.setString(3, d.getCorreo() == null ? "" : d.getCorreo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar docente en la base de datos: " + e.getMessage(), e);
        }
    }

    public void eliminar(String numEmpleado) {
        String sql = "DELETE FROM Docentes WHERE numEmpleado = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, numEmpleado);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar docente: " + e.getMessage(), e);
        }
    }
}
