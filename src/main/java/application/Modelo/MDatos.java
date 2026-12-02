package application.Modelo;

/**
 * Fachada principal del Modelo (MVC): centraliza la inicialización de Access,
 * catálogos, servicio de apartados y cierre limpio de la conexión.
 */
public class MDatos {
    private final Catalogo catalogo;
    private final ApartadoService apartados;

    public MDatos() {
        this.catalogo = new Catalogo();
        this.apartados = new ApartadoService(catalogo);
        DatosDemo.cargar(catalogo, apartados);
    }

    public Catalogo getCatalogo() {
        return catalogo;
    }

    public ApartadoService getApartados() {
        return apartados;
    }

    public void recargar() {
        catalogo.recargar();
        apartados.recargar();
    }

    public void cerrar() {
        ConexionBD.cerrar();
    }
}
