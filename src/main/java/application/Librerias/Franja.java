package application.Librerias;

import java.time.LocalTime;

public record Franja(LocalTime inicio, LocalTime fin, String texto, String tipo) {
    public boolean traslapa(LocalTime i, LocalTime f) { return inicio.isBefore(f) && i.isBefore(fin); }
}
