package application.Modelo;

import application.Modelo.DocenteDAO;
import application.Modelo.EspacioDAO;
import application.Modelo.ConexionBD;
import application.Modelo.Docente;
import application.Modelo.Edificios;
import application.Modelo.Espacio;
import application.Modelo.TipoEspacio;

import java.util.ArrayList;
import java.util.List;

/**
 * Catálogos de espacios y docentes con persistencia directa en base de datos Microsoft Access.
 */
public class Catalogo {
    private final EspacioDAO espacioDAO;
    private final DocenteDAO docenteDAO;
    private final List<Espacio> espacios = new ArrayList<>();
    private final List<Docente> docentes = new ArrayList<>();

    public Catalogo() {
        this(new EspacioDAO(), new DocenteDAO());
    }

    public Catalogo(EspacioDAO espacioDAO, DocenteDAO docenteDAO) {
        this.espacioDAO = espacioDAO;
        this.docenteDAO = docenteDAO;
        ConexionBD.inicializarTablas();
        recargar();
    }

    /** Recarga los datos desde la base de datos de Access a la memoria de la aplicación. */
    public synchronized void recargar() {
        espacios.clear();
        docentes.clear();
        espacios.addAll(espacioDAO.obtenerTodos());
        docentes.addAll(docenteDAO.obtenerTodos());
    }

    public List<Espacio> getEspacios() { return espacios; }
    public List<Docente> getDocentes() { return docentes; }

    public Espacio buscarEspacio(String id) {
        if (id == null) return null;
        for (Espacio e : espacios) {
            if (e.getId().equalsIgnoreCase(id.trim())) return e;
        }
        Espacio desdeBD = espacioDAO.obtenerPorId(id.trim());
        if (desdeBD != null) {
            espacios.add(desdeBD);
        }
        return desdeBD;
    }

    public Docente buscarDocente(String numEmpleado) {
        if (numEmpleado == null) return null;
        for (Docente d : docentes) {
            if (d.getNumEmpleado().equalsIgnoreCase(numEmpleado.trim())) return d;
        }
        Docente desdeBD = docenteDAO.obtenerPorNumEmpleado(numEmpleado.trim());
        if (desdeBD != null) {
            docentes.add(desdeBD);
        }
        return desdeBD;
    }

    public Espacio agregarEspacio(String id, String nombre, TipoEspacio tipo, String ubicacion, int capacidad, String equipo, String responsable) {
        if (id == null || id.isBlank() || nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("Clave y nombre son obligatorios.");
        if (tipo == null) throw new IllegalArgumentException("Seleccione el tipo de espacio.");
        if (capacidad <= 0) throw new IllegalArgumentException("La capacidad debe ser mayor que cero.");
        if (ubicacion == null || !Edificios.TODOS.contains(ubicacion.trim()))
            throw new IllegalArgumentException("Seleccione el edificio (" + String.join(" o ", Edificios.TODOS) + ").");
        if (espacioDAO.existe(id.trim()) || espacios.stream().anyMatch(e -> e.getId().equalsIgnoreCase(id.trim())))
            throw new IllegalArgumentException("Ya existe un espacio con la clave " + id.trim() + ".");

        Espacio e = new Espacio(id.trim(), nombre.trim(), tipo, n(ubicacion), capacidad, n(equipo), n(responsable), true);
        espacioDAO.insertar(e);
        espacios.add(e);
        return e;
    }

    public void actualizarEstadoActivo(Espacio e) {
        if (e == null) return;
        espacioDAO.actualizarActivo(e.getId(), e.isActivo());
    }

    public Docente agregarDocente(String numEmpleado, String nombre, String correo) {
        if (numEmpleado == null || numEmpleado.isBlank() || nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("Número de empleado y nombre son obligatorios.");
        if (docenteDAO.existe(numEmpleado.trim()) || docentes.stream().anyMatch(d -> d.getNumEmpleado().equalsIgnoreCase(numEmpleado.trim())))
            throw new IllegalArgumentException("Ya existe un docente con el número " + numEmpleado.trim() + ".");

        Docente d = new Docente(numEmpleado.trim(), nombre.trim(), n(correo));
        docenteDAO.insertar(d);
        docentes.add(d);
        return d;
    }

    private static String n(String s) { return s == null ? "" : s.trim(); }
}
