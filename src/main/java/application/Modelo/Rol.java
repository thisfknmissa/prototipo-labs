package application.Modelo;

public enum Rol {
    JEFE_LABORATORIO("Jefe de Laboratorio"), AUXILIAR("Auxiliar de Laboratorio");
    private final String etiqueta;
    Rol(String etiqueta) { this.etiqueta = etiqueta; }
    @Override public String toString() { return etiqueta; }
}
