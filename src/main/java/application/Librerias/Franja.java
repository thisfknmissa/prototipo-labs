package application.Librerias;

import java.time.LocalTime;

/** Segmento ocupado de un espacio en un día (para el calendario). tipo: APROBADA, PENDIENTE o BLOQUEO. */
public record Franja(LocalTime inicio, LocalTime fin, String texto, String tipo) {
    public boolean traslapa(LocalTime i, LocalTime f) { return inicio.isBefore(f) && i.isBefore(fin); }
}
