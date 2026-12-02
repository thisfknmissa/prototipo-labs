package application.Modelo;

public enum EstadoSolicitud {
    PENDIENTE("Pendiente"), APROBADA("Aprobada"), RECHAZADA("Rechazada"), NO_SE_PRESENTO("No se presentó"), REALIZADA("Realizada");
    private final String etiqueta;
    EstadoSolicitud(String etiqueta) { this.etiqueta = etiqueta; }
    @Override public String toString() { return etiqueta; }
}
