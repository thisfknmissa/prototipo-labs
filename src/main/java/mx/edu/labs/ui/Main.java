package mx.edu.labs.ui;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import mx.edu.labs.model.Rol;
import mx.edu.labs.service.*;

import java.util.List;

/** Prototipo JavaFX: apartado de espacios y laboratorios (datos en memoria, solo demostración). */
public class Main extends Application {
    private final Catalogo catalogo = new Catalogo();
    private final ApartadoService apartados = new ApartadoService(catalogo);
    private Stage stage;
    private Scene scene;
    private boolean sugerenciaMostrada = false;

    public static void main(String[] args) { launch(args); }

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        Ui.ventana = primaryStage;
        DatosDemo.cargar(catalogo, apartados);

        // Una sola escena para toda la aplicación: así el tamaño (maximizada o pantalla completa) se conserva al cambiar de pantalla.
        scene = new Scene(new StackPane(), 1280, 800);
        scene.getStylesheets().add(Ui.css());
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.F11) {
                stage.setFullScreen(!stage.isFullScreen());
                e.consume();
            }
        });

        stage.setTitle("Apartado de espacios y laboratorios — Facultad de Ingeniería (prototipo)");
        stage.setScene(scene);
        stage.setMinWidth(1020);
        stage.setMinHeight(680);
        stage.setMaximized(true);
        stage.setFullScreenExitHint("Presione F11 o Esc para salir de pantalla completa");
        mostrarMenu();
        stage.show();
    }

    private void cambiar(Parent raiz) { scene.setRoot(raiz); }

    // =====================================================================================
    //  Menú principal (portada): el programa no entra directo al login
    // =====================================================================================
    private void mostrarMenu() {
        StackPane circulo = new StackPane(Ui.icono(36, Color.WHITE, Ui.ICONO_CALENDARIO));
        circulo.setMinSize(76, 76);
        circulo.setPrefSize(76, 76);
        circulo.setMaxSize(76, 76);
        circulo.setBackground(new Background(new BackgroundFill(Color.web("#FFFFFF", 0.16), new CornerRadii(38), Insets.EMPTY)));

        Label titulo = new Label("Apartado de espacios");
        titulo.getStyleClass().add("inicio-titulo");
        Label sub = new Label("Laboratorios, salones y otros espacios  ·  Facultad de Ingeniería");
        sub.getStyleClass().add("inicio-sub");
        sub.setWrapText(true);
        sub.setAlignment(Pos.CENTER);
        sub.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        Button ingresar = botonEntrar();
        ingresar.setText("Ingresar al sistema");
        ingresar.setOnAction(e -> mostrarLoginApartados());

        Button ayuda = new Button("¿Cómo funciona?");
        ayuda.setMaxWidth(Double.MAX_VALUE);
        ayuda.setOnAction(e -> Ui.info("¿Cómo funciona?",
                "Los docentes no usan el sistema: sus datos los toma el personal de laboratorio.\n\n"
              + "Auxiliar de Laboratorio: solicita apartados con los datos del docente y, en el registro de uso, anota la entrada y la salida o marca \"No se presentó\" cuando el docente no llega.\n\n"
              + "Jefe de Laboratorio: se encarga de todo el sistema. Además de lo anterior, aprueba o rechaza solicitudes, "
              + "administra docentes, espacios y bloqueos, y consulta reportes.\n\n"
              + "El calendario muestra la disponibilidad de cada espacio por semana."));

        Button salir = Ui.peligro("Salir");
        salir.setMaxWidth(Double.MAX_VALUE);
        salir.setOnAction(e -> {
            if (Ui.confirmar("¿Desea cerrar el programa?")) {
                mx.edu.labs.db.ConexionBD.cerrar();
                Platform.exit();
            }
        });

        VBox tarjeta = new VBox(12, ingresar, ayuda, salir);
        tarjeta.getStyleClass().add("acceso-tarjeta");
        tarjeta.setPrefWidth(400);
        tarjeta.setMinWidth(340);
        tarjeta.setMaxWidth(400);
        tarjeta.setMaxHeight(Region.USE_PREF_SIZE);

        Node logo = Ui.logo(230);
        VBox centro = new VBox(22, logo != null ? logo : circulo, titulo, sub, tarjeta);
        centro.setAlignment(Pos.CENTER);
        centro.setMaxWidth(640);
        centro.setMaxHeight(Region.USE_PREF_SIZE);
        centro.setPadding(new Insets(20));

        Label pie = new Label("Base de datos persistente Microsoft Access (.accdb) conectada vía UCanAccess.");
        pie.getStyleClass().add("inicio-pie");
        StackPane.setAlignment(pie, Pos.BOTTOM_CENTER);
        StackPane.setMargin(pie, new Insets(0, 0, 20, 0));

        StackPane raiz = new StackPane(centro, pie);
        raiz.getStyleClass().add("fondo-inicio");

        // Sugerencia al abrir el programa (solo la primera vez): aparece, se queda unos segundos y se desvanece.
        if (!sugerenciaMostrada) {
            sugerenciaMostrada = true;
            Label sug = new Label("Sugerencia:  presione F11 para usar el programa en pantalla completa (Esc para salir de ella).");
            sug.getStyleClass().add("sugerencia");
            sug.setWrapText(true);
            sug.setMouseTransparent(true);
            sug.setOpacity(0);
            StackPane.setAlignment(sug, Pos.TOP_CENTER);
            StackPane.setMargin(sug, new Insets(26, 30, 0, 30));
            raiz.getChildren().add(sug);

            javafx.animation.FadeTransition entra = new javafx.animation.FadeTransition(javafx.util.Duration.millis(700), sug);
            entra.setToValue(1);
            javafx.animation.PauseTransition espera = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(9));
            javafx.animation.FadeTransition sale = new javafx.animation.FadeTransition(javafx.util.Duration.millis(900), sug);
            sale.setToValue(0);
            sale.setOnFinished(e -> raiz.getChildren().remove(sug));
            new javafx.animation.SequentialTransition(entra, espera, sale).play();
        }
        cambiar(raiz);
    }

    // =====================================================================================
    //  Accesos (simulados)
    // =====================================================================================
    private ToggleButton opcion(ToggleGroup grupo, String titulo, String descripcion) {
        Label t = new Label(titulo);
        t.setStyle("-fx-font-size:15px; -fx-font-weight:bold; -fx-text-fill:#0F2A4A;");
        Label d = new Label(descripcion);
        d.getStyleClass().add("rol-desc");
        d.setWrapText(true);
        ToggleButton b = new ToggleButton();
        b.setGraphic(new VBox(3, t, d));
        b.getStyleClass().add("rol-btn");
        b.setToggleGroup(grupo);
        b.setMaxWidth(Double.MAX_VALUE);
        // Altura fija: evita que un botón se estire de más cuando la ventana cambia de tamaño.
        d.setMinHeight(Region.USE_PREF_SIZE);
        b.setMinHeight(84);
        b.setPrefHeight(84);
        b.setMaxHeight(84);
        return b;
    }

    private void evitarSinSeleccion(ToggleGroup grupo) {
        grupo.selectedToggleProperty().addListener((o, anterior, nuevo) -> {
            if (nuevo == null && anterior != null) anterior.setSelected(true);
        });
    }

    private Region marcoAcceso(String titulo, String subtitulo, Node... contenido) {
        Label t = new Label(titulo);
        t.getStyleClass().add("acceso-titulo");
        Label s = new Label(subtitulo);
        s.getStyleClass().add("subtitulo-pagina");
        s.setWrapText(true);
        VBox tarjeta = new VBox(18, t, s);
        tarjeta.getChildren().addAll(contenido);
        tarjeta.getStyleClass().add("acceso-tarjeta");
        tarjeta.setMaxWidth(540);
        tarjeta.setMinWidth(420);
        tarjeta.setMaxHeight(Region.USE_PREF_SIZE);

        StackPane raiz = new StackPane(tarjeta);
        raiz.getStyleClass().add("fondo-acceso");
        raiz.setPadding(new Insets(30));
        return raiz;
    }

    private Button botonVolver() {
        Button b = Ui.enlace("◀   Volver al menú");
        b.setMaxWidth(Double.MAX_VALUE);
        b.setOnAction(e -> mostrarMenu());
        return b;
    }

    private Button botonEntrar() {
        Button b = Ui.primario("Entrar");
        b.setDefaultButton(true);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setStyle("-fx-font-size:15px; -fx-padding:12 18;");
        return b;
    }

    // ---------------- Apartado de espacios ----------------
    private void mostrarLoginApartados() {
        ToggleGroup grupo = new ToggleGroup();
        evitarSinSeleccion(grupo);
        ToggleButton bJefe = opcion(grupo, Rol.JEFE_LABORATORIO.toString(),
                "Se encarga de todo el sistema: aprueba solicitudes, administra espacios, docentes y reportes");
        ToggleButton bAux = opcion(grupo, Rol.AUXILIAR.toString(),
                "Solicita apartados con los datos del docente y registra la entrada y la salida");
        bJefe.setSelected(true);

        Button entrar = botonEntrar();
        entrar.setOnAction(e -> {
            Rol rol = grupo.getSelectedToggle() == bAux ? Rol.AUXILIAR : Rol.JEFE_LABORATORIO;
            mostrarPrincipalApartados(new Sesion(rol, rol.toString()));
        });

        cambiar((Parent) marcoAcceso("Apartado de espacios",
                "Elija con qué rol desea ingresar.",
                bJefe, bAux, entrar, botonVolver()));
        entrar.requestFocus();
    }

    private void mostrarPrincipalApartados(Sesion sesion) {
        boolean jefe = sesion.rol() == Rol.JEFE_LABORATORIO;
        Shell sh = new Shell("Apartado de espacios", sesion.nombre(), "Acceso simulado", this::mostrarLoginApartados);
        sh.agregar("Calendario", () -> new CalendarioView(apartados).getRoot());
        sh.agregar("Solicitar apartado", () -> new SolicitudFormView(apartados, sesion).getRoot());
        sh.agregar("Solicitudes", () -> new SolicitudesView(apartados, sesion).getRoot());
        sh.agregar("Registro de uso", () -> new UsoView(apartados).getRoot());
        if (jefe) {
            sh.agregar("Docentes", () -> new DocentesView(catalogo).getRoot());
            sh.agregar("Espacios y bloqueos", () -> new EspaciosView(catalogo, apartados).getRoot());
            sh.agregar("Reportes", () -> new ReportesView(apartados).getRoot());
        }
        sh.iniciar();
        cambiar((Parent) sh.getRoot());
    }
}
