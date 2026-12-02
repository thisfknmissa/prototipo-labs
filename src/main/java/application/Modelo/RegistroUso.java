package application.Modelo;

import java.time.LocalTime;

public class RegistroUso {
    private LocalTime horaEntrada, horaSalida;
    private String observaciones = "";
    public LocalTime getHoraEntrada() { return horaEntrada; }
    public void setHoraEntrada(LocalTime h) { this.horaEntrada = h; }
    public LocalTime getHoraSalida() { return horaSalida; }
    public void setHoraSalida(LocalTime h) { this.horaSalida = h; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String o) { this.observaciones = o == null ? "" : o; }
}
