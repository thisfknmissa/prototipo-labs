package application.Modelo;

import application.Librerias.Franja;
import application.Modelo.BloqueoDAO;
import application.Modelo.RegistroUsoDAO;
import application.Modelo.SolicitudDAO;
import application.Modelo.*;

import java.io.IOException;
import java.nio.file.Path;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Lógica de negocio del apartado de espacios conectada a la base de datos Microsoft Access.
 */
public class ApartadoService {
    // SUPUESTO por validar en entrevista con los jefes de espacio.
    public static final LocalTime APERTURA = LocalTime.of(7, 0);
    public static final LocalTime CIERRE = LocalTime.of(21, 0);

    private final Catalogo catalogo;
    private final SolicitudDAO solicitudDAO;
    private final BloqueoDAO bloqueoDAO;
    private final RegistroUsoDAO registroUsoDAO;

    private final List<Espacio> espacios;
    private final List<Docente> docentes;
    private final List<Solicitud> solicitudes = new ArrayList<>();
    private final List<Bloqueo> bloqueos = new ArrayList<>();
    private int sigSolicitud = 1, sigBloqueo = 1;

    public ApartadoService(Catalogo catalogo) {
        this(catalogo, new SolicitudDAO(), new BloqueoDAO(), new RegistroUsoDAO());
    }

    public ApartadoService(Catalogo catalogo, SolicitudDAO solicitudDAO, BloqueoDAO bloqueoDAO, RegistroUsoDAO registroUsoDAO) {
        this.catalogo = catalogo;
        this.solicitudDAO = solicitudDAO;
        this.bloqueoDAO = bloqueoDAO;
        this.registroUsoDAO = registroUsoDAO;
        this.espacios = catalogo.getEspacios();
        this.docentes = catalogo.getDocentes();
        recargar();
    }

    /** Recarga solicitudes y bloqueos desde la base de datos Access. */
    public synchronized void recargar() {
        solicitudes.clear();
        bloqueos.clear();
        solicitudes.addAll(solicitudDAO.obtenerTodos(catalogo));
        bloqueos.addAll(bloqueoDAO.obtenerTodos(catalogo));
        sigSolicitud = Math.max(sigSolicitud, solicitudDAO.obtenerSiguienteId());
        sigBloqueo = Math.max(sigBloqueo, bloqueoDAO.obtenerSiguienteId());
    }

    public Catalogo getCatalogo() { return catalogo; }

    public List<Espacio> getEspacios() { return espacios; }
    public List<Docente> getDocentes() { return docentes; }
    public List<Solicitud> getSolicitudes() { return solicitudes; }
    public List<Bloqueo> getBloqueos() { return bloqueos; }

    // ---------- Disponibilidad (CU-02) ----------
    /** Devuelve la lista de errores/conflictos; lista vacía = disponible. */
    public List<String> validar(Espacio lab, LocalDate fecha, LocalTime ini, LocalTime fin, int alumnos, Integer excluirId) {
        List<String> e = new ArrayList<>();
        if (lab == null || fecha == null || ini == null || fin == null) {
            e.add("Seleccione espacio, fecha y horario.");
            return e;
        }
        if (!lab.isActivo()) e.add("El espacio no está activo.");
        if (fecha.isBefore(LocalDate.now())) e.add("La fecha no puede ser anterior a hoy.");
        if (fecha.getDayOfWeek() == DayOfWeek.SUNDAY) e.add("No hay servicio los domingos.");
        if (!fin.isAfter(ini)) e.add("La hora de fin debe ser posterior a la hora de inicio.");
        else if (ini.isBefore(APERTURA) || fin.isAfter(CIERRE))
            e.add("El horario debe estar entre " + APERTURA + " y " + CIERRE + ".");
        if (alumnos <= 0) e.add("El número de alumnos debe ser mayor que cero.");
        else if (alumnos > lab.getCapacidad())
            e.add("Los " + alumnos + " alumnos exceden la capacidad del espacio (" + lab.getCapacidad() + ").");
        if (fin.isAfter(ini)) {
            for (Solicitud s : solicitudes) {
                if (s.getEstado() == EstadoSolicitud.APROBADA && s.getEspacio().getId().equals(lab.getId())
                        && s.getFecha().equals(fecha) && traslapa(ini, fin, s.getHoraInicio(), s.getHoraFin())
                        && (excluirId == null || s.getId() != excluirId))
                    e.add("Traslape con el apartado aprobado #" + s.getId() + " (" + s.getHoraInicio() + "-" + s.getHoraFin()
                            + ", " + s.getDocente().getNombre() + ").");
            }
            for (Bloqueo b : bloqueos) {
                if (b.getEspacio().getId().equals(lab.getId()) && b.getFecha().equals(fecha)
                        && traslapa(ini, fin, b.getHoraInicio(), b.getHoraFin()))
                    e.add("El espacio está bloqueado (" + b.getMotivo() + ", " + b.getHoraInicio() + "-" + b.getHoraFin() + ").");
            }
        }
        return e;
    }

    private static boolean traslapa(LocalTime a1, LocalTime a2, LocalTime b1, LocalTime b2) {
        return a1.isBefore(b2) && b1.isBefore(a2);
    }

    /** CU-03: propone horas de inicio libres el mismo día con la misma duración. */
    public List<LocalTime> sugerirHorarios(Espacio lab, LocalDate fecha, int alumnos, Duration dur) {
        List<LocalTime> res = new ArrayList<>();
        if (lab == null || fecha == null || dur == null || dur.isZero() || dur.isNegative()) return res;
        for (LocalTime t = APERTURA; !t.plus(dur).isAfter(CIERRE); t = t.plusMinutes(30)) {
            if (validar(lab, fecha, t, t.plus(dur), alumnos, null).isEmpty()) res.add(t);
        }
        return res;
    }

    // ---------- Solicitud y flujo de estados (CU-01, CU-04, CU-05) ----------
    public Solicitud solicitar(Espacio lab, Docente doc, String materia, String grupo, int alumnos,
                               LocalDate fecha, LocalTime ini, LocalTime fin, String requerimientos) {
        List<String> errores = new ArrayList<>();
        if (doc == null) errores.add("Falta el docente solicitante.");
        if (materia == null || materia.isBlank()) errores.add("La materia es obligatoria.");
        if (grupo == null || grupo.isBlank()) errores.add("El grupo es obligatorio.");
        errores.addAll(validar(lab, fecha, ini, fin, alumnos, null));
        if (!errores.isEmpty()) throw new IllegalArgumentException(String.join("\n", errores));

        int id = sigSolicitud++;
        Solicitud s = new Solicitud(id, lab, doc, materia.trim(), grupo.trim(), alumnos, fecha, ini, fin,
                requerimientos == null ? "" : requerimientos.trim());
        solicitudDAO.insertar(s);
        solicitudes.add(s);
        return s;
    }

    // Primero se guarda en la base de datos y después se actualiza el objeto en memoria, para que ambos no queden desfasados si falla el guardado.
    public void aprobar(Solicitud s) {
        exigirEstado(s, EstadoSolicitud.PENDIENTE);
        List<String> errores = validar(s.getEspacio(), s.getFecha(), s.getHoraInicio(), s.getHoraFin(), s.getAlumnos(), s.getId());
        if (!errores.isEmpty()) throw new IllegalArgumentException("No se puede aprobar:\n" + String.join("\n", errores));
        solicitudDAO.actualizarEstado(s.getId(), EstadoSolicitud.APROBADA, "");
        s.setEstado(EstadoSolicitud.APROBADA);
    }

    public void rechazar(Solicitud s, String motivo) {
        exigirEstado(s, EstadoSolicitud.PENDIENTE);
        if (motivo == null || motivo.isBlank()) throw new IllegalArgumentException("El motivo del rechazo es obligatorio.");
        solicitudDAO.actualizarEstado(s.getId(), EstadoSolicitud.RECHAZADA, motivo.trim());
        s.setMotivoRechazo(motivo.trim());
        s.setEstado(EstadoSolicitud.RECHAZADA);
    }

    /** Registro de uso: el docente no llegó al apartado aprobado; queda como "No se presentó" y el horario se libera. */
    public void marcarNoSePresento(Solicitud s) {
        exigirEstado(s, EstadoSolicitud.APROBADA);
        if (s.getUso() != null && s.getUso().getHoraEntrada() != null)
            throw new IllegalStateException("El apartado #" + s.getId() + " ya tiene entrada registrada.");
        solicitudDAO.actualizarEstado(s.getId(), EstadoSolicitud.NO_SE_PRESENTO, "");
        s.setEstado(EstadoSolicitud.NO_SE_PRESENTO);
    }

    private void exigirEstado(Solicitud s, EstadoSolicitud esperado) {
        if (s.getEstado() != esperado)
            throw new IllegalStateException("La solicitud #" + s.getId() + " está " + s.getEstado() + "; se esperaba " + esperado + ".");
    }

    // ---------- Bloqueos (CU-08) ----------
    public Bloqueo bloquear(Espacio lab, LocalDate fecha, LocalTime ini, LocalTime fin, String motivo) {
        if (lab == null || fecha == null || ini == null || fin == null) throw new IllegalArgumentException("Complete todos los campos.");
        if (!fin.isAfter(ini)) throw new IllegalArgumentException("La hora de fin debe ser posterior a la de inicio.");
        if (motivo == null || motivo.isBlank()) throw new IllegalArgumentException("El motivo es obligatorio.");

        int id = sigBloqueo++;
        Bloqueo b = new Bloqueo(id, lab, fecha, ini, fin, motivo.trim());
        bloqueoDAO.insertar(b);
        bloqueos.add(b);
        return b;
    }

    // ---------- Uso (CU-09) ----------
    public void registrarEntrada(Solicitud s, LocalTime hora) {
        exigirEstado(s, EstadoSolicitud.APROBADA);
        RegistroUso u = s.getUso() == null ? new RegistroUso() : s.getUso();
        u.setHoraEntrada(hora);
        s.setUso(u);
        registroUsoDAO.guardarOActualizar(s.getId(), u);
    }

    public void registrarSalida(Solicitud s, LocalTime hora, String observaciones) {
        if (s.getUso() == null || s.getUso().getHoraEntrada() == null)
            throw new IllegalStateException("Primero registre la entrada.");
        if (hora.isBefore(s.getUso().getHoraEntrada())) throw new IllegalArgumentException("La salida no puede ser anterior a la entrada.");
        s.getUso().setHoraSalida(hora);
        s.getUso().setObservaciones(observaciones);
        s.setEstado(EstadoSolicitud.REALIZADA);
        registroUsoDAO.guardarOActualizar(s.getId(), s.getUso());
        solicitudDAO.actualizarEstado(s.getId(), EstadoSolicitud.REALIZADA, "");
    }

    // ---------- Consultas (CU-06) ----------
    public List<Franja> franjas(Espacio lab, LocalDate fecha) {
        List<Franja> res = new ArrayList<>();
        for (Solicitud s : solicitudes) {
            if (!s.getEspacio().getId().equals(lab.getId()) || !s.getFecha().equals(fecha)) continue;
            if (s.getEstado() == EstadoSolicitud.APROBADA || s.getEstado() == EstadoSolicitud.REALIZADA)
                res.add(new Franja(s.getHoraInicio(), s.getHoraFin(), s.getMateria() + " · " + s.getDocente().getNombre(), "APROBADA"));
            else if (s.getEstado() == EstadoSolicitud.PENDIENTE)
                res.add(new Franja(s.getHoraInicio(), s.getHoraFin(), "(pendiente) " + s.getMateria(), "PENDIENTE"));
        }
        for (Bloqueo b : bloqueos)
            if (b.getEspacio().getId().equals(lab.getId()) && b.getFecha().equals(fecha))
                res.add(new Franja(b.getHoraInicio(), b.getHoraFin(), "Bloqueado: " + b.getMotivo(), "BLOQUEO"));
        return res;
    }

    public List<Solicitud> solicitudesDe(Docente d) {
        return solicitudes.stream().filter(s -> s.getDocente().getNumEmpleado().equals(d.getNumEmpleado())).collect(Collectors.toList());
    }

    public List<Solicitud> aprobadasDelDia(LocalDate fecha) {
        return solicitudes.stream()
                .filter(s -> s.getFecha().equals(fecha) && (s.getEstado() == EstadoSolicitud.APROBADA || s.getEstado() == EstadoSolicitud.REALIZADA
                        || s.getEstado() == EstadoSolicitud.NO_SE_PRESENTO))
                .sorted(Comparator.comparing(Solicitud::getHoraInicio)).collect(Collectors.toList());
    }

    // ---------- Reportes (CU-10) ----------
    public String reporteUso(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null || hasta.isBefore(desde)) throw new IllegalArgumentException("Rango de fechas inválido.");
        List<Solicitud> rango = solicitudes.stream()
                .filter(s -> !s.getFecha().isBefore(desde) && !s.getFecha().isAfter(hasta)).collect(Collectors.toList());
        StringBuilder sb = new StringBuilder();
        sb.append("REPORTE DE USO DE LABORATORIOS\nPeriodo: ").append(desde).append(" al ").append(hasta).append("\n");
        sb.append("=".repeat(56)).append("\n\nSolicitudes por estado:\n");
        for (EstadoSolicitud e : EstadoSolicitud.values())
            sb.append(String.format("  %-16s %d%n", e, rango.stream().filter(s -> s.getEstado() == e).count()));
        sb.append("\nUso por espacio (apartados aprobados/realizados):\n");
        sb.append(String.format("    %-34s %10s %8s%n", "Espacio", "Apartados", "Horas"));
        for (String edificio : Edificios.TODOS) {
            sb.append("  ").append(edificio).append("\n");
            for (Espacio l : espacios) {
                if (!edificio.equals(l.getUbicacion())) continue;
                List<Solicitud> ok = rango.stream().filter(s -> s.getEspacio().getId().equals(l.getId())
                        && (s.getEstado() == EstadoSolicitud.APROBADA || s.getEstado() == EstadoSolicitud.REALIZADA)).collect(Collectors.toList());
                sb.append(String.format("    %-34s %10d %8.1f%n", l.getNombre(), ok.size(), ok.stream().mapToDouble(Solicitud::horas).sum()));
            }
        }
        Map<String, Long> porDoc = rango.stream().filter(s -> s.getEstado() == EstadoSolicitud.APROBADA || s.getEstado() == EstadoSolicitud.REALIZADA)
                .collect(Collectors.groupingBy(s -> s.getDocente().getNombre(), TreeMap::new, Collectors.counting()));
        sb.append("\nApartados por docente:\n");
        if (porDoc.isEmpty()) sb.append("  (sin datos)\n");
        porDoc.forEach((k, v) -> sb.append(String.format("  %-28s %d%n", k, v)));
        return sb.toString();
    }

    /** Guarda el reporte como nombreBase_ddMMyyyy_HHmmss.txt (mismo criterio que el proyecto base). */
    public Path exportar(String contenido, String nombreBase, Path carpeta) throws IOException {
        return Exportador.guardar(contenido, nombreBase, carpeta);
    }
}
