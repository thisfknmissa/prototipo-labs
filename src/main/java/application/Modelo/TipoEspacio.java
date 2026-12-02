package application.Modelo;

public enum TipoEspacio {
    LABORATORIO("Laboratorio"), SALON("Salón"), OTRO("Otro espacio");
    private final String etiqueta;
    TipoEspacio(String etiqueta) { this.etiqueta = etiqueta; }
    @Override public String toString() { return etiqueta; }
}
