package application.Modelo;

public class Docente {
    private final String numEmpleado, nombre, correo;
    public Docente(String numEmpleado, String nombre, String correo) {
        this.numEmpleado = numEmpleado; this.nombre = nombre; this.correo = correo == null ? "" : correo;
    }
    public String getNumEmpleado() { return numEmpleado; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    @Override public String toString() { return nombre; }
}
