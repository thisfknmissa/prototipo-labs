package mx.edu.labs.ui;

import javafx.animation.FadeTransition;
import javafx.beans.property.IntegerProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.function.Supplier;

/**
 * Marco de la aplicación: barra lateral oscura con la navegación a la izquierda
 * y el contenido a la derecha, que se estira al ocupar toda la pantalla.
 */
public class Shell {
    private final BorderPane raiz = new BorderPane();
    private final VBox nav = new VBox(6);
    private final ToggleGroup grupo = new ToggleGroup();
    private final StackPane area = new StackPane();
    private ToggleButton primero;
    private ScrollPane actual;
    private boolean reseleccionando;

    public Shell(String modulo, String usuario, String detalle, Runnable alSalir) {
        Label marca = new Label("FACULTAD DE INGENIERÍA");
        marca.getStyleClass().add("lateral-marca");
        Label mod = new Label(modulo);
        mod.getStyleClass().add("lateral-modulo");
        mod.setWrapText(true);
        VBox cabecera = new VBox(4, marca, mod);

        Region sep = new Region();
        sep.getStyleClass().add("lateral-separador");

        Label nombre = new Label(usuario);
        nombre.getStyleClass().add("usuario-nombre");
        nombre.setWrapText(true);
        Label rol = new Label(detalle);
        rol.getStyleClass().add("usuario-rol");
        rol.setWrapText(true);
        VBox chip = new VBox(2, nombre, rol);
        chip.getStyleClass().add("usuario-chip");

        Button salir = new Button("◀   Cambiar de rol");
        salir.getStyleClass().add("lateral-salir");
        salir.setMaxWidth(Double.MAX_VALUE);
        salir.setOnAction(e -> alSalir.run());

        Region relleno = new Region();
        VBox.setVgrow(relleno, Priority.ALWAYS);

        VBox lateral = new VBox(18, cabecera, sep, nav, relleno, chip, salir);
        lateral.getStyleClass().add("lateral");
        lateral.setPadding(new Insets(26, 18, 20, 18));
        lateral.setMinWidth(240);
        lateral.setPrefWidth(270);
        lateral.setMaxWidth(270);

        area.getStyleClass().add("contenido");
        raiz.setLeft(lateral);
        raiz.setCenter(area);

        grupo.selectedToggleProperty().addListener((o, anterior, nuevo) -> {
            if (reseleccionando) return;
            if (nuevo == null) { // un clic sobre la opción activa no debe dejar el menú sin selección
                if (anterior != null) {
                    reseleccionando = true;
                    anterior.setSelected(true);
                    reseleccionando = false;
                }
                return;
            }
            @SuppressWarnings("unchecked")
            Supplier<Node> vista = (Supplier<Node>) ((ToggleButton) nuevo).getUserData();
            mostrar(vista.get());
        });
    }

    public Node getRoot() { return raiz; }

    /** Agrega una opción al menú; la vista se construye cada vez que se elige. */
    public ToggleButton agregar(String texto, Supplier<Node> vista) {
        ToggleButton b = new ToggleButton(texto);
        b.getStyleClass().add("nav-btn");
        b.setToggleGroup(grupo);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setUserData(vista);
        nav.getChildren().add(b);
        if (primero == null) primero = b;
        return b;
    }

    /** Igual que {@link #agregar}, con un globo rojo que muestra un número (p. ej. avisos sin leer). */
    public ToggleButton agregarConInsignia(String texto, Supplier<Node> vista, IntegerProperty cuenta) {
        ToggleButton b = agregar(texto, vista);
        Label globo = new Label();
        globo.getStyleClass().add("insignia-nav");
        globo.textProperty().bind(cuenta.asString());
        globo.visibleProperty().bind(cuenta.greaterThan(0));
        globo.setMouseTransparent(true);
        StackPane.setAlignment(globo, Pos.CENTER_RIGHT);
        StackPane.setMargin(globo, new Insets(0, 12, 0, 0));
        int i = nav.getChildren().indexOf(b);
        nav.getChildren().remove(b);
        nav.getChildren().add(i, new StackPane(b, globo));
        return b;
    }

    /** Selecciona la primera opción y muestra su contenido. */
    public void iniciar() {
        if (primero != null) primero.setSelected(true);
    }

    private void mostrar(Node contenido) {
        if (actual != null) actual.setContent(null);
        area.getChildren().clear();
        ScrollPane sp = new ScrollPane(contenido);
        sp.setFitToWidth(true);
        sp.setFitToHeight(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        sp.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        sp.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        actual = sp;
        area.getChildren().add(sp);
        FadeTransition ft = new FadeTransition(Duration.millis(200), sp);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.play();
    }
}
