package application.Modelo;

/** Espacio físico apartable: laboratorio, salón u otro (auditorio, sala de juntas, etc.). */
public class Espacio {
    private final String id;
    private final TipoEspacio tipo;
    private final String nombre, ubicacion, equipamiento, responsable;
    private int capacidad;
    private boolean activo = true;

    public Espacio(String id, String nombre, TipoEspacio tipo, String ubicacion, int capacidad, String equipamiento, String responsable) {
        this(id, nombre, tipo, ubicacion, capacidad, equipamiento, responsable, true);
    }

    public Espacio(String id, String nombre, TipoEspacio tipo, String ubicacion, int capacidad, String equipamiento, String responsable, boolean activo) {
        this.id = id; this.nombre = nombre; this.tipo = tipo; this.ubicacion = ubicacion;
        this.capacidad = capacidad; this.equipamiento = equipamiento; this.responsable = responsable;
        this.activo = activo;
    }
    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public TipoEspacio getTipo() { return tipo; }
    public String getUbicacion() { return ubicacion; }
    public int getCapacidad() { return capacidad; }
    public void setCapacidad(int capacidad) { this.capacidad = capacidad; }
    public String getEquipamiento() { return equipamiento; }
    public String getResponsable() { return responsable; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    @Override public String toString() { return nombre; }
}
