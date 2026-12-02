package application.Modelo;

import java.time.LocalDate;
import java.time.LocalTime;

public class Bloqueo {
    private final int id;
    private final Espacio espacio;
    private final LocalDate fecha;
    private final LocalTime horaInicio, horaFin;
    private final String motivo;
    public Bloqueo(int id, Espacio espacio, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String motivo) {
        this.id = id; this.espacio = espacio; this.fecha = fecha;
        this.horaInicio = horaInicio; this.horaFin = horaFin; this.motivo = motivo;
    }
    public int getId() { return id; }
    public Espacio getEspacio() { return espacio; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public String getMotivo() { return motivo; }
}
