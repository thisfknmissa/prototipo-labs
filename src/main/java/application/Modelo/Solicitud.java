package application.Modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Solicitud {
    private final int id;
    private final Espacio espacio;
    private final Docente docente;
    private final String materia, grupo, requerimientos;
    private final int alumnos;
    private final LocalDate fecha;
    private final LocalTime horaInicio, horaFin;
    private final LocalDateTime creadaEn;
    private EstadoSolicitud estado = EstadoSolicitud.PENDIENTE;
    private String motivoRechazo = "";
    private RegistroUso uso;

    public Solicitud(int id, Espacio espacio, Docente docente, String materia, String grupo, int alumnos,
                     LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String requerimientos) {
        this(id, espacio, docente, materia, grupo, alumnos, fecha, horaInicio, horaFin, requerimientos,
             LocalDateTime.now(), EstadoSolicitud.PENDIENTE, "", null);
    }

    public Solicitud(int id, Espacio espacio, Docente docente, String materia, String grupo, int alumnos,
                     LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String requerimientos,
                     LocalDateTime creadaEn, EstadoSolicitud estado, String motivoRechazo, RegistroUso uso) {
        this.id = id; this.espacio = espacio; this.docente = docente; this.materia = materia;
        this.grupo = grupo; this.alumnos = alumnos; this.fecha = fecha; this.horaInicio = horaInicio;
        this.horaFin = horaFin; this.requerimientos = requerimientos;
        this.creadaEn = creadaEn != null ? creadaEn : LocalDateTime.now();
        this.estado = estado != null ? estado : EstadoSolicitud.PENDIENTE;
        this.motivoRechazo = motivoRechazo != null ? motivoRechazo : "";
        this.uso = uso;
    }
    public int getId() { return id; }
    public Espacio getEspacio() { return espacio; }
    public Docente getDocente() { return docente; }
    public String getMateria() { return materia; }
    public String getGrupo() { return grupo; }
    public String getRequerimientos() { return requerimientos; }
    public int getAlumnos() { return alumnos; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public LocalDateTime getCreadaEn() { return creadaEn; }
    public EstadoSolicitud getEstado() { return estado; }
    public void setEstado(EstadoSolicitud estado) { this.estado = estado; }
    public String getMotivoRechazo() { return motivoRechazo; }
    public void setMotivoRechazo(String m) { this.motivoRechazo = m; }
    public RegistroUso getUso() { return uso; }
    public void setUso(RegistroUso uso) { this.uso = uso; }
    public double horas() { return java.time.Duration.between(horaInicio, horaFin).toMinutes() / 60.0; }
}
