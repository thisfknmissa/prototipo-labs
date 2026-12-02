package application.Modelo;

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
