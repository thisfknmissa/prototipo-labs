package mx.edu.labs.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.stage.Window;

import mx.edu.labs.model.Edificios;
import mx.edu.labs.model.Espacio;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Utilidades comunes de interfaz: estilos, diálogos, tablas, tarjetas e iconos. */
public final class Ui {
    private static final String CSS = cargarCss();

    /** Busca la hoja de estilos junto a esta clase (funciona en Eclipse, Maven y con módulos). */
    private static String cargarCss() {
        java.net.URL url = Ui.class.getResource("estilos.css");
        if (url == null) url = Ui.class.getResource("/estilos.css");
        if (url == null)
            throw new IllegalStateException("No se encontró estilos.css. Debe estar en el mismo paquete que Ui (mx/edu/labs/ui). "
                    + "En Eclipse: clic derecho al proyecto > Refresh (F5) y Project > Clean.");
        return url.toExternalForm();
    }

    /**
     * Logo de la Facultad (archivo logo-fi.png, junto a esta clase) dentro de una tarjeta blanca de esquinas redondeadas.
     * Devuelve null si el archivo no se encuentra, para que la pantalla siga funcionando sin él.
     */
    public static Node logo(double ancho) {
        java.net.URL url = Ui.class.getResource("logo-fi.png");
        if (url == null) return null;
        ImageView vista = new ImageView(new Image(url.toExternalForm()));
        vista.setPreserveRatio(true);
        vista.setSmooth(true);
        vista.setFitWidth(ancho);
        StackPane interior = new StackPane(vista);
        Rectangle recorte = new Rectangle();
        recorte.setArcWidth(36);
        recorte.setArcHeight(36);
        recorte.widthProperty().bind(interior.widthProperty());
        recorte.heightProperty().bind(interior.heightProperty());
        interior.setClip(recorte);
        StackPane tarjeta = new StackPane(interior);
        tarjeta.setStyle("-fx-background-color:white; -fx-background-radius:18; -fx-effect:dropshadow(gaussian, rgba(0,0,0,0.30), 22, 0, 0, 8);");
        tarjeta.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        return tarjeta;
    }

    /** Ventana principal; se usa como dueña de los diálogos para que aparezcan sobre la pantalla completa. */
    static Window ventana;

    private Ui() { }

    public static String css() { return CSS; }

    // ------------------------------------------------------------------ Diálogos

    public static void info(String titulo, String mensaje) { alerta(Alert.AlertType.INFORMATION, titulo, mensaje); }
    public static void error(String titulo, String mensaje) { alerta(Alert.AlertType.ERROR, titulo, mensaje); }

    private static void alerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert a = new Alert(tipo);
        a.setTitle(titulo);
        a.setHeaderText(titulo);
        a.setContentText(mensaje);
        estilizar(a);
        a.showAndWait();
    }

    public static boolean confirmar(String mensaje) {
        ButtonType si = new ButtonType("Sí", ButtonBar.ButtonData.OK_DONE);
        ButtonType no = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, mensaje, si, no);
        a.setTitle("Confirmar");
        a.setHeaderText("¿Está seguro?");
        estilizar(a);
        Optional<ButtonType> r = a.showAndWait();
        return r.isPresent() && r.get() == si;
    }

    public static Optional<String> pedirTexto(String titulo, String pregunta) {
        TextInputDialog d = new TextInputDialog();
        d.setTitle(titulo);
        d.setHeaderText(titulo);
        d.setContentText(pregunta);
        estilizar(d);
        return d.showAndWait();
    }

    private static void estilizar(Dialog<?> d) {
        d.getDialogPane().getStylesheets().add(CSS);
        d.getDialogPane().setMinWidth(420);
        if (ventana != null) d.initOwner(ventana);
    }

    // ------------------------------------------------------------------ Textos y estructura

    public static Label titulo(String t) {
        Label l = new Label(t);
        l.getStyleClass().add("titulo-pagina");
        return l;
    }

    public static Label seccion(String t) {
        Label l = new Label(t);
        l.getStyleClass().add("titulo-seccion");
        return l;
    }

    public static Label suave(String t) {
        Label l = new Label(t);
        l.getStyleClass().add("texto-suave");
        l.setWrapText(true);
        return l;
    }

    /** Página estándar: título, subtítulo opcional y contenido, con márgenes cómodos. */
    public static VBox pagina(String titulo, String subtitulo, Node... hijos) {
        VBox cab = new VBox(3, titulo(titulo));
        if (subtitulo != null && !subtitulo.isBlank()) {
            Label s = new Label(subtitulo);
            s.getStyleClass().add("subtitulo-pagina");
            s.setWrapText(true);
            cab.getChildren().add(s);
        }
        VBox v = new VBox(18);
        v.setPadding(new Insets(28, 34, 28, 34));
        v.getChildren().add(cab);
        v.getChildren().addAll(hijos);
        return v;
    }

    /** Contenedor blanco con sombra suave. */
    public static VBox tarjeta(Node... hijos) {
        VBox v = new VBox(14, hijos);
        v.getStyleClass().add("tarjeta");
        return v;
    }

    /**
     * Separa los espacios por edificio: al elegir un edificio, la lista de espacios solo muestra los de ese edificio.
     * Devuelve una acción para volver a filtrar (p. ej. después de agregar un espacio al catálogo).
     */
    public static Runnable vincularEdificio(ComboBox<String> cbEdificio, ComboBox<Espacio> cbEspacio, List<Espacio> todos) {
        cbEdificio.getItems().setAll(Edificios.TODOS);
        cbEdificio.setMaxWidth(Double.MAX_VALUE);
        cbEspacio.setMaxWidth(Double.MAX_VALUE);
        Runnable filtrar = () -> {
            Espacio previo = cbEspacio.getValue();
            String ed = cbEdificio.getValue();
            List<Espacio> lista = todos.stream().filter(e -> e.getUbicacion().equals(ed)).collect(Collectors.toList());
            cbEspacio.getItems().setAll(lista);
            if (previo != null && lista.contains(previo)) cbEspacio.setValue(previo);
            else cbEspacio.setValue(lista.isEmpty() ? null : lista.get(0));
        };
        cbEdificio.valueProperty().addListener((o, a, b) -> filtrar.run());
        cbEdificio.getSelectionModel().selectFirst();
        return filtrar;
    }

    /** Etiqueta pequeña encima de un control. */
    public static VBox campo(String etiqueta, Node control) {
        String t = etiqueta.endsWith(":") ? etiqueta.substring(0, etiqueta.length() - 1) : etiqueta;
        Label l = new Label(t);
        l.getStyleClass().add("etiqueta-campo");
        if (control instanceof Region r) r.setMaxWidth(Double.MAX_VALUE);
        VBox v = new VBox(5, l, control);
        v.setFillWidth(true);
        return v;
    }

    /** Indicador numérico con descripción (p. ej. "Pendientes"). */
    public static VBox stat(Label valor, String texto) {
        valor.getStyleClass().add("stat-valor");
        Label t = new Label(texto.toUpperCase(Locale.ROOT));
        t.getStyleClass().add("stat-texto");
        VBox v = new VBox(2, valor, t);
        v.getStyleClass().add("stat");
        v.setMinWidth(150);
        return v;
    }

    // ------------------------------------------------------------------ Botones

    public static Button primario(String t) { return boton(t, "btn-primario"); }
    public static Button exito(String t) { return boton(t, "btn-exito"); }
    public static Button peligro(String t) { return boton(t, "btn-peligro"); }
    public static Button enlace(String t) { return boton(t, "btn-enlace"); }

    private static Button boton(String t, String clase) {
        Button b = new Button(t);
        b.getStyleClass().add(clase);
        return b;
    }

    // ------------------------------------------------------------------ Mensajes de resultado

    /** Etiqueta oculta hasta que se llame a {@link #mostrar}. */
    public static Label mensaje() {
        Label l = new Label();
        l.setWrapText(true);
        l.setMaxWidth(Double.MAX_VALUE);
        l.setVisible(false);
        l.setManaged(false);
        return l;
    }

    /** tipo: "ok", "error" o "info". */
    public static void mostrar(Label l, String tipo, String texto) {
        l.getStyleClass().removeAll("msg", "msg-ok", "msg-error", "msg-info");
        l.getStyleClass().addAll("msg", "msg-" + tipo);
        l.setText(texto);
        l.setVisible(true);
        l.setManaged(true);
    }

    public static void ocultar(Label l) {
        l.setVisible(false);
        l.setManaged(false);
    }

    // ------------------------------------------------------------------ Tablas

    public static <T> TableColumn<T, String> col(String titulo, double ancho, Function<T, String> f) {
        TableColumn<T, String> c = new TableColumn<>(titulo);
        c.setCellValueFactory(cd -> new SimpleStringProperty(f.apply(cd.getValue())));
        c.setPrefWidth(ancho);
        return c;
    }

    /** Columna que muestra el valor como insignia de color (Pendiente, Aprobada, Vencido, Sí…). */
    public static <T> TableColumn<T, String> colEstado(String titulo, double ancho, Function<T, String> f) {
        TableColumn<T, String> c = col(titulo, ancho, f);
        c.setCellFactory(tc -> new TableCell<T, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(null);
                setGraphic(empty || item == null || item.isBlank() ? null : insignia(item));
            }
        });
        return c;
    }

    public static Label insignia(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().addAll("insignia", claseEstado(texto));
        return l;
    }

    private static String claseEstado(String t) {
        return switch (t.toLowerCase(Locale.ROOT)) {
            case "aprobada", "devuelto", "sí", "si" -> "ins-verde";
            case "pendiente" -> "ins-ambar";
            case "rechazada", "vencido", "no se presentó" -> "ins-rojo";
            case "no" -> "ins-gris";
            default -> "ins-azul"; // Realizada, Activo…
        };
    }

    /** Ajusta la tabla para que use todo el ancho disponible y muestre un texto cuando está vacía. */
    @SuppressWarnings("deprecation")
    public static <T> TableView<T> configurar(TableView<T> t, String textoVacio) {
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPlaceholder(new Label(textoVacio));
        t.setPrefHeight(360);
        return t;
    }

    /** Horas en pasos de 30 min entre apertura y cierre. */
    public static List<LocalTime> horas(LocalTime desde, LocalTime hasta) {
        List<LocalTime> l = new ArrayList<>();
        for (LocalTime t = desde; !t.isAfter(hasta); t = t.plusMinutes(30)) l.add(t);
        return l;
    }

    // ------------------------------------------------------------------ Iconos vectoriales (24 x 24)

    public static final String[] ICONO_CALENDARIO = {
            "M5 4H19A2 2 0 0 1 21 6V20A2 2 0 0 1 19 22H5A2 2 0 0 1 3 20V6A2 2 0 0 1 5 4ZM5 10V20H19V10Z",
            "M7 1.5H9V5.5H7ZM15 1.5H17V5.5H15Z"};
    public static final String[] ICONO_LIBRO = {
            "M2.5 5Q7.5 3 12 6Q16.5 3 21.5 5V19Q16.5 17 12 20Q7.5 17 2.5 19ZM11.4 7.5H12.6V18.5H11.4Z"};
    public static final String[] ICONO_SABANA = {
            "M3 3H11V11H3ZM13 3H21V11H13ZM3 13H11V21H3ZM13 13H21V21H13Z"};

    public static Node icono(double tam, Color color, String... trazos) {
        Group g = new Group();
        for (String d : trazos) {
            SVGPath p = new SVGPath();
            p.setContent(d);
            p.setFill(color);
            p.setFillRule(FillRule.EVEN_ODD);
            g.getChildren().add(p);
        }
        double esc = tam / 24.0;
        g.setScaleX(esc);
        g.setScaleY(esc);
        StackPane caja = new StackPane(g);
        caja.setMinSize(tam, tam);
        caja.setPrefSize(tam, tam);
        caja.setMaxSize(tam, tam);
        return caja;
    }
}
