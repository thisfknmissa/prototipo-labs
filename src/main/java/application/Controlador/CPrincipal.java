package application.Controlador;

import application.Librerias.Franja;
import application.Modelo.ApartadoService;
import application.Modelo.Catalogo;
import application.Modelo.Docente;
import application.Modelo.Edificios;
import application.Modelo.Espacio;
import application.Modelo.EstadoSolicitud;
import application.Modelo.MDatos;
import application.Modelo.Rol;
import application.Modelo.Sesion;
import application.Modelo.Solicitud;
import application.Modelo.TipoEspacio;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Controlador principal (MVC): coordina la navegación entre pantallas,
 * los eventos de los controles de CVista y la comunicación con el modelo MDatos.
 */
public class CPrincipal {
    private static final Locale ES = Locale.of("es", "MX");

    private final CVista vista;
    private final MDatos datos;
    private final Stage stage;
    private final String cssUrl;

    private Sesion sesionActual;
    private boolean sugerenciaMostrada = false;
    private boolean reseleccionandoNav = false;

    private final ToggleGroup grupoRol = new ToggleGroup();
    private final ToggleGroup grupoNav = new ToggleGroup();

    private Runnable filtrarCal;
    private Runnable filtrarSol;
    private Runnable filtrarBloq;

    public CPrincipal(CVista vista, MDatos datos, Stage stage) {
        this.vista = vista;
        this.datos = datos;
        this.stage = stage;
        var url = getClass().getResource("/application/Vista/estilos.css");
        this.cssUrl = url != null ? url.toExternalForm() : null;

        inicializarPortadaYLogin();
        inicializarNavegacion();
        inicializarCalendario();
        inicializarSolicitar();
        inicializarSolicitudes();
        inicializarUso();
        inicializarDocentes();
        inicializarEspacios();
        inicializarReportes();

        mostrarPantalla(vista.getPaneInicio());
        mostrarSugerenciaF11();
    }

    // =========================================================================
    //  Portada y Login
    // =========================================================================

    private void inicializarPortadaYLogin() {
        // Esquinas redondeadas en el logo institucional
        if (vista.getImgLogoInicio().getParent() instanceof StackPane interior) {
            Rectangle recorte = new Rectangle();
            recorte.setArcWidth(36);
            recorte.setArcHeight(36);
            recorte.widthProperty().bind(interior.widthProperty());
            recorte.heightProperty().bind(interior.heightProperty());
            interior.setClip(recorte);
        }

        vista.getBtnInicioIngresar().setOnAction(e -> mostrarPantalla(vista.getPaneLogin()));
        vista.getBtnInicioAyuda().setOnAction(e -> info("¿Cómo funciona?",
                "Los docentes no usan el sistema: sus datos los toma el personal de laboratorio.\n\n"
              + "Auxiliar de Laboratorio: solicita apartados con los datos del docente y, en el registro de uso, anota la entrada y la salida o marca \"No se presentó\" cuando el docente no llega.\n\n"
              + "Jefe de Laboratorio: se encarga de todo el sistema. Además de lo anterior, aprueba o rechaza solicitudes, "
              + "administra docentes, espacios y bloqueos, y consulta reportes.\n\n"
              + "El calendario muestra la disponibilidad de cada espacio por semana."));
        vista.getBtnInicioSalir().setOnAction(e -> {
            if (confirmar("¿Desea cerrar el programa?")) {
                datos.cerrar();
                Platform.exit();
            }
        });

        vista.getTbRolJefe().setToggleGroup(grupoRol);
        vista.getTbRolAuxiliar().setToggleGroup(grupoRol);
        evitarSinSeleccion(grupoRol);

        vista.getBtnLoginEntrar().setOnAction(e -> {
            Rol rol = grupoRol.getSelectedToggle() == vista.getTbRolAuxiliar()
                    ? Rol.AUXILIAR : Rol.JEFE_LABORATORIO;
            ingresarConRol(new Sesion(rol, rol.toString()));
        });
        vista.getBtnLoginVolver().setOnAction(e -> mostrarPantalla(vista.getPaneInicio()));
    }

    private void mostrarSugerenciaF11() {
        if (sugerenciaMostrada) return;
        sugerenciaMostrada = true;
        Label sug = vista.getLblSugerencia();
        sug.setVisible(true);
        sug.setManaged(true);
        FadeTransition entra = new FadeTransition(Duration.millis(700), sug);
        entra.setToValue(1);
        PauseTransition espera = new PauseTransition(Duration.seconds(9));
        FadeTransition sale = new FadeTransition(Duration.millis(900), sug);
        sale.setToValue(0);
        sale.setOnFinished(e -> {
            sug.setVisible(false);
            sug.setManaged(false);
        });
        new SequentialTransition(entra, espera, sale).play();
    }

    private void mostrarPantalla(Node pantalla) {
        for (Node n : List.of(vista.getPaneInicio(), vista.getPaneLogin(), vista.getPanePrincipal())) {
            boolean activa = (n == pantalla);
            n.setVisible(activa);
            n.setManaged(activa);
        }
    }

    private void ingresarConRol(Sesion sesion) {
        this.sesionActual = sesion;
        boolean jefe = sesion.rol() == Rol.JEFE_LABORATORIO;

        vista.getLblUsuarioNombre().setText(sesion.nombre());
        vista.getLblUsuarioRol().setText("Acceso simulado");

        for (ToggleButton b : List.of(vista.getBtnNavDocentes(), vista.getBtnNavEspacios(), vista.getBtnNavReportes())) {
            b.setVisible(jefe);
            b.setManaged(jefe);
        }

        vista.getBoxSolAcciones().setVisible(jefe);
        vista.getBoxSolAcciones().setManaged(jefe);
        vista.getLblSolSubtitulo().setText(jefe
                ? "Revise, apruebe o rechace las solicitudes de los docentes."
                : "Consulte el estado de las solicitudes. La aprobación la realiza el jefe de laboratorio.");

        mostrarPantalla(vista.getPanePrincipal());
        reseleccionandoNav = true;
        grupoNav.selectToggle(null);
        reseleccionandoNav = false;
        vista.getBtnNavCalendario().setSelected(true);
    }

    // =========================================================================
    //  Navegación lateral
    // =========================================================================

    private void inicializarNavegacion() {
        List<ToggleButton> botones = List.of(
                vista.getBtnNavCalendario(),
                vista.getBtnNavSolicitar(),
                vista.getBtnNavSolicitudes(),
                vista.getBtnNavUso(),
                vista.getBtnNavDocentes(),
                vista.getBtnNavEspacios(),
                vista.getBtnNavReportes()
        );
        for (ToggleButton b : botones) {
            b.setToggleGroup(grupoNav);
        }

        grupoNav.selectedToggleProperty().addListener((o, anterior, nuevo) -> {
            if (reseleccionandoNav) return;
            if (nuevo == null) {
                if (anterior != null) {
                    reseleccionandoNav = true;
                    anterior.setSelected(true);
                    reseleccionandoNav = false;
                }
                return;
            }
            mostrarVistaDesdeNav((ToggleButton) nuevo);
        });

        vista.getBtnCambiarRol().setOnAction(e -> mostrarPantalla(vista.getPaneLogin()));
    }

    private void mostrarVistaDesdeNav(ToggleButton btn) {
        VBox objetivo = vista.getViewCalendario();
        if (btn == vista.getBtnNavCalendario()) {
            objetivo = vista.getViewCalendario();
            if (filtrarCal != null) filtrarCal.run();
            pintarCalendario();
        } else if (btn == vista.getBtnNavSolicitar()) {
            objetivo = vista.getViewSolicitar();
            refrescarSolicitar();
        } else if (btn == vista.getBtnNavSolicitudes()) {
            objetivo = vista.getViewSolicitudes();
            refrescarSolicitudes();
        } else if (btn == vista.getBtnNavUso()) {
            objetivo = vista.getViewUso();
            refrescarUso();
        } else if (btn == vista.getBtnNavDocentes()) {
            objetivo = vista.getViewDocentes();
            refrescarDocentes();
        } else if (btn == vista.getBtnNavEspacios()) {
            objetivo = vista.getViewEspacios();
            refrescarEspacios();
        } else if (btn == vista.getBtnNavReportes()) {
            objetivo = vista.getViewReportes();
        }

        for (VBox v : List.of(
                vista.getViewCalendario(), vista.getViewSolicitar(), vista.getViewSolicitudes(),
                vista.getViewUso(), vista.getViewDocentes(), vista.getViewEspacios(), vista.getViewReportes())) {
            boolean activo = (v == objetivo);
            v.setVisible(activo);
            v.setManaged(activo);
        }
        FadeTransition ft = new FadeTransition(Duration.millis(200), objetivo);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.play();
    }

    // =========================================================================
    //  1. Calendario Semanal
    // =========================================================================

    private void inicializarCalendario() {
        ApartadoService svc = datos.getApartados();
        vista.getDpCalFecha().setValue(LocalDate.now());
        filtrarCal = vincularEdificio(vista.getCbCalEdificio(), vista.getCbCalEspacio(), svc.getEspacios());

        vista.getBtnCalAnterior().setOnAction(e -> vista.getDpCalFecha().setValue(vista.getDpCalFecha().getValue().minusWeeks(1)));
        vista.getBtnCalSiguiente().setOnAction(e -> vista.getDpCalFecha().setValue(vista.getDpCalFecha().getValue().plusWeeks(1)));
        vista.getBtnCalHoy().setOnAction(e -> vista.getDpCalFecha().setValue(LocalDate.now()));
        vista.getCbCalEspacio().valueProperty().addListener((o, a, b) -> pintarCalendario());
        vista.getDpCalFecha().valueProperty().addListener((o, a, b) -> pintarCalendario());
        pintarCalendario();
    }

    private void pintarCalendario() {
        GridPane grid = vista.getGridCalendario();
        grid.getChildren().clear();
        grid.getColumnConstraints().clear();
        grid.getRowConstraints().clear();

        Espacio lab = vista.getCbCalEspacio().getValue();
        LocalDate ref = vista.getDpCalFecha().getValue();
        if (lab == null || ref == null) return;

        LocalDate lunes = ref.with(DayOfWeek.MONDAY);
        DateTimeFormatter corto = DateTimeFormatter.ofPattern("d MMM", ES);
        vista.getLblCalSemana().setText("Semana del " + lunes.format(corto) + " al "
                + lunes.plusDays(5).format(corto) + " · " + lab.getNombre());

        ColumnConstraints cHora = new ColumnConstraints(72);
        cHora.setMinWidth(72);
        grid.getColumnConstraints().add(cHora);
        for (int d = 0; d < 6; d++) {
            ColumnConstraints c = new ColumnConstraints();
            c.setPercentWidth(100.0 / 6);
            c.setMinWidth(110);
            c.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().add(c);
        }

        RowConstraints cabecera = new RowConstraints(46);
        cabecera.setMinHeight(46);
        grid.getRowConstraints().add(cabecera);

        grid.add(celda("Hora", "cal-enc"), 0, 0);
        for (int d = 0; d < 6; d++) {
            LocalDate dia = lunes.plusDays(d);
            String nombre = dia.getDayOfWeek().getDisplayName(TextStyle.SHORT, ES);
            String t = capitalizar(nombre.replace(".", "")) + " " + dia.getDayOfMonth() + "/" + dia.getMonthValue();
            Label enc = celda(t, "cal-enc");
            if (dia.equals(LocalDate.now())) enc.getStyleClass().add("cal-enc-hoy");
            grid.add(enc, d + 1, 0);
        }

        ApartadoService svc = datos.getApartados();
        int fila = 1;
        for (LocalTime h = ApartadoService.APERTURA; h.isBefore(ApartadoService.CIERRE); h = h.plusHours(1)) {
            RowConstraints rc = new RowConstraints();
            rc.setMinHeight(42);
            rc.setVgrow(Priority.ALWAYS);
            grid.getRowConstraints().add(rc);

            grid.add(celda(h.toString(), "cal-hora"), 0, fila);
            for (int d = 0; d < 6; d++) {
                LocalDate dia = lunes.plusDays(d);
                Franja ocupada = null;
                for (Franja f : svc.franjas(lab, dia)) {
                    if (f.traslapa(h, h.plusHours(1))) {
                        ocupada = f;
                        if ("BLOQUEO".equals(f.tipo())) break;
                    }
                }
                String clase = "cal-celda";
                String texto = "";
                if (ocupada != null) {
                    clase = switch (ocupada.tipo()) {
                        case "APROBADA" -> "cal-aprobada";
                        case "PENDIENTE" -> "cal-pendiente";
                        default -> "cal-bloqueo";
                    };
                    if (!ocupada.inicio().isBefore(h)) {
                        texto = ocupada.texto() + "\n" + ocupada.inicio() + " – " + ocupada.fin();
                    }
                }
                Label c = celda(texto, "cal-celda");
                if (!"cal-celda".equals(clase)) c.getStyleClass().add(clase);
                grid.add(c, d + 1, fila);
            }
            fila++;
        }
    }

    private Label celda(String texto, String clase) {
        Label l = new Label(texto);
        l.getStyleClass().add(clase);
        l.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        l.setAlignment(Pos.CENTER);
        l.setWrapText(true);
        return l;
    }

    // =========================================================================
    //  2. Solicitar Apartado
    // =========================================================================

    private void inicializarSolicitar() {
        ApartadoService svc = datos.getApartados();
        vista.getDpSolFecha().setValue(LocalDate.now());
        vista.getSpSolAlumnos().setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 200, 20));
        vista.getCbSolInicio().getItems().setAll(horas(ApartadoService.APERTURA, ApartadoService.CIERRE.minusMinutes(30)));
        vista.getCbSolFin().getItems().setAll(horas(ApartadoService.APERTURA.plusMinutes(30), ApartadoService.CIERRE));
        vista.getCbSolInicio().setValue(LocalTime.of(9, 0));
        vista.getCbSolFin().setValue(LocalTime.of(11, 0));

        filtrarSol = vincularEdificio(vista.getCbSolEdificio(), vista.getCbSolEspacio(), svc.getEspacios());

        vista.getCbSolDocente().valueProperty().addListener((o, a, b) -> actualizarInfoDocente());
        vista.getCbSolEspacio().valueProperty().addListener((o, a, b) -> actualizarInfoLab());

        vista.getBtnSolVerificar().setOnAction(e -> verificarDisponibilidad());
        vista.getBtnSolEnviar().setOnAction(e -> enviarSolicitud());

        refrescarSolicitar();
    }

    private void refrescarSolicitar() {
        ApartadoService svc = datos.getApartados();
        Docente previo = vista.getCbSolDocente().getValue();
        vista.getCbSolDocente().getItems().setAll(svc.getDocentes());
        if (previo != null && svc.getDocentes().contains(previo)) {
            vista.getCbSolDocente().setValue(previo);
        } else {
            vista.getCbSolDocente().getSelectionModel().selectFirst();
        }
        if (filtrarSol != null) filtrarSol.run();
        actualizarInfoDocente();
        actualizarInfoLab();
    }

    private void actualizarInfoDocente() {
        Docente d = vista.getCbSolDocente().getValue();
        vista.getLblSolInfoDocente().setText(d == null
                ? "No hay docentes registrados. El jefe de laboratorio debe agregarlos en la pestaña Docentes."
                : "Núm. de empleado: " + d.getNumEmpleado()
                + (d.getCorreo().isBlank() ? "" : " · Correo: " + d.getCorreo()));
    }

    private void actualizarInfoLab() {
        Espacio l = vista.getCbSolEspacio().getValue();
        vista.getLblSolInfoEspacio().setText(l == null ? "" : "Capacidad: " + l.getCapacidad() + " · " + l.getEquipamiento());
    }

    private int alumnosSeleccionados() {
        try {
            vista.getSpSolAlumnos().increment(0);
            return vista.getSpSolAlumnos().getValue();
        } catch (RuntimeException ex) {
            return 0;
        }
    }

    private void verificarDisponibilidad() {
        ApartadoService svc = datos.getApartados();
        List<String> errores = svc.validar(
                vista.getCbSolEspacio().getValue(),
                vista.getDpSolFecha().getValue(),
                vista.getCbSolInicio().getValue(),
                vista.getCbSolFin().getValue(),
                alumnosSeleccionados(),
                null);
        if (errores.isEmpty()) {
            mostrarMensaje(vista.getLblSolResultado(), "ok", "✔ Disponible: puede enviar la solicitud.");
        } else {
            mostrarConflicto(errores);
        }
    }

    private void mostrarConflicto(List<String> errores) {
        StringBuilder sb = new StringBuilder("✖ No se puede apartar:\n• " + String.join("\n• ", errores));
        LocalTime ini = vista.getCbSolInicio().getValue();
        LocalTime fin = vista.getCbSolFin().getValue();
        if (ini != null && fin != null && fin.isAfter(ini)) {
            List<LocalTime> sug = datos.getApartados().sugerirHorarios(
                    vista.getCbSolEspacio().getValue(),
                    vista.getDpSolFecha().getValue(),
                    alumnosSeleccionados(),
                    java.time.Duration.between(ini, fin));
            sb.append("\n\nHorarios libres sugeridos ese día (inicio, misma duración): ");
            sb.append(sug.isEmpty() ? "ninguno. Pruebe otro día u otro espacio."
                    : sug.stream().map(LocalTime::toString).collect(Collectors.joining(", ")));
        }
        mostrarMensaje(vista.getLblSolResultado(), "error", sb.toString());
    }

    private void enviarSolicitud() {
        if (vista.getCbSolDocente().getValue() == null) {
            mostrarMensaje(vista.getLblSolResultado(), "error", "✖ Seleccione al docente que solicita el apartado.");
            return;
        }
        try {
            Solicitud s = datos.getApartados().solicitar(
                    vista.getCbSolEspacio().getValue(),
                    vista.getCbSolDocente().getValue(),
                    vista.getTfSolMateria().getText(),
                    vista.getTfSolGrupo().getText(),
                    alumnosSeleccionados(),
                    vista.getDpSolFecha().getValue(),
                    vista.getCbSolInicio().getValue(),
                    vista.getCbSolFin().getValue(),
                    vista.getTaSolReq().getText());
            mostrarMensaje(vista.getLblSolResultado(), "ok",
                    "✔ Solicitud #" + s.getId() + " enviada. Queda PENDIENTE de aprobación del jefe de espacio.");
            vista.getTfSolMateria().clear();
            vista.getTfSolGrupo().clear();
            vista.getTaSolReq().clear();
        } catch (IllegalStateException ex) {
            mostrarConflicto(List.of(ex.getMessage()));
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(vista.getLblSolResultado(), "error", "✖ " + ex.getMessage());
        }
    }

    // =========================================================================
    //  3. Solicitudes (Aprobación / Rechazo)
    // =========================================================================

    private void inicializarSolicitudes() {
        vista.getCbSolFiltroEstado().getItems().add("Todos");
        vista.getCbSolFiltroEstado().getItems().addAll((Object[]) EstadoSolicitud.values());
        vista.getCbSolFiltroEstado().getSelectionModel().selectFirst();
        vista.getCbSolFiltroEstado().setPrefWidth(200);
        vista.getCbSolFiltroEstado().valueProperty().addListener((o, a, b) -> refrescarSolicitudes());

        configurarTabla(vista.getTblSolicitudes(), "No hay solicitudes que mostrar.");
        asignarColumna(vista.getColSolId(), s -> String.valueOf(s.getId()));
        asignarColumna(vista.getColSolEspacio(), s -> s.getEspacio().getNombre());
        asignarColumna(vista.getColSolDocente(), s -> s.getDocente().getNombre());
        asignarColumna(vista.getColSolMateria(), Solicitud::getMateria);
        asignarColumna(vista.getColSolGrupo(), Solicitud::getGrupo);
        asignarColumna(vista.getColSolAlumnos(), s -> String.valueOf(s.getAlumnos()));
        asignarColumna(vista.getColSolFecha(), s -> s.getFecha().toString());
        asignarColumna(vista.getColSolHorario(), s -> s.getHoraInicio() + " - " + s.getHoraFin());
        asignarColumnaEstado(vista.getColSolEstado(), s -> s.getEstado().toString());
        asignarColumna(vista.getColSolMotivo(), Solicitud::getMotivoRechazo);

        var sinSeleccion = vista.getTblSolicitudes().getSelectionModel().selectedItemProperty().isNull();
        vista.getBtnSolAprobar().disableProperty().bind(sinSeleccion);
        vista.getBtnSolRechazar().disableProperty().bind(sinSeleccion);

        vista.getBtnSolAprobar().setOnAction(e -> aprobarSolicitud());
        vista.getBtnSolRechazar().setOnAction(e -> rechazarSolicitud());

        refrescarSolicitudes();
    }

    private void refrescarSolicitudes() {
        List<Solicitud> base = datos.getApartados().getSolicitudes();
        vista.getLblSolTotal().setText(String.valueOf(base.size()));
        vista.getLblSolPendientes().setText(String.valueOf(base.stream().filter(s -> s.getEstado() == EstadoSolicitud.PENDIENTE).count()));
        vista.getLblSolAprobadas().setText(String.valueOf(base.stream().filter(s -> s.getEstado() == EstadoSolicitud.APROBADA).count()));

        Object filtro = vista.getCbSolFiltroEstado().getValue();
        if (filtro instanceof EstadoSolicitud e) {
            base = base.stream().filter(s -> s.getEstado() == e).collect(Collectors.toList());
        }
        vista.getTblSolicitudes().setItems(FXCollections.observableArrayList(base));
        vista.getTblSolicitudes().refresh();
    }

    private void aprobarSolicitud() {
        Solicitud s = vista.getTblSolicitudes().getSelectionModel().getSelectedItem();
        if (s == null) {
            info("Seleccione", "Seleccione una solicitud de la tabla.");
            return;
        }
        try {
            datos.getApartados().aprobar(s);
            info("Aprobada", "Solicitud #" + s.getId() + " aprobada.");
        } catch (RuntimeException ex) {
            error("No se pudo aprobar", ex.getMessage());
        }
        refrescarSolicitudes();
    }

    private void rechazarSolicitud() {
        Solicitud s = vista.getTblSolicitudes().getSelectionModel().getSelectedItem();
        if (s == null) {
            info("Seleccione", "Seleccione una solicitud de la tabla.");
            return;
        }
        pedirTexto("Rechazar solicitud", "Motivo del rechazo:").ifPresent(m -> {
            try {
                datos.getApartados().rechazar(s, m);
            } catch (RuntimeException ex) {
                error("No se pudo rechazar", ex.getMessage());
            }
        });
        refrescarSolicitudes();
    }

    // =========================================================================
    //  4. Registro de Uso (Bitácora)
    // =========================================================================

    private void inicializarUso() {
        vista.getDpUsoDia().setValue(LocalDate.now());
        vista.getDpUsoDia().valueProperty().addListener((o, a, b) -> refrescarUso());

        configurarTabla(vista.getTblUso(), "No hay apartados aprobados para este día.");
        asignarColumna(vista.getColUsoId(), s -> String.valueOf(s.getId()));
        asignarColumna(vista.getColUsoEspacio(), s -> s.getEspacio().getNombre());
        asignarColumna(vista.getColUsoDocente(), s -> s.getDocente().getNombre());
        asignarColumna(vista.getColUsoMateria(), Solicitud::getMateria);
        asignarColumna(vista.getColUsoHorario(), s -> s.getHoraInicio() + " - " + s.getHoraFin());
        asignarColumna(vista.getColUsoEntrada(), s -> s.getUso() == null || s.getUso().getHoraEntrada() == null ? "—" : s.getUso().getHoraEntrada().toString());
        asignarColumna(vista.getColUsoSalida(), s -> s.getUso() == null || s.getUso().getHoraSalida() == null ? "—" : s.getUso().getHoraSalida().toString());
        asignarColumnaEstado(vista.getColUsoEstado(), s -> s.getEstado().toString());
        asignarColumna(vista.getColUsoObs(), s -> s.getUso() == null ? "" : s.getUso().getObservaciones());

        var seleccionado = vista.getTblUso().getSelectionModel().selectedItemProperty();
        var noAprobada = Bindings.createBooleanBinding(
                () -> seleccionado.get() == null || seleccionado.get().getEstado() != EstadoSolicitud.APROBADA, seleccionado);
        var noSePresentoSel = Bindings.createBooleanBinding(
                () -> seleccionado.get() == null || seleccionado.get().getEstado() == EstadoSolicitud.NO_SE_PRESENTO, seleccionado);

        vista.getBtnUsoEntrada().disableProperty().bind(noAprobada);
        vista.getBtnUsoNoSePresento().disableProperty().bind(noAprobada);
        vista.getBtnUsoSalida().disableProperty().bind(noSePresentoSel);

        vista.getBtnUsoNoSePresento().setOnAction(e -> {
            Solicitud s = vista.getTblUso().getSelectionModel().getSelectedItem();
            if (s == null) { info("Seleccione", "Seleccione un apartado."); return; }
            if (!confirmar("¿Registrar que " + s.getDocente().getNombre() + " no se presentó al apartado #" + s.getId() + "?\nEl horario quedará libre.")) return;
            try {
                datos.getApartados().marcarNoSePresento(s);
            } catch (RuntimeException ex) {
                error("No se pudo registrar", ex.getMessage());
            }
            refrescarUso();
        });

        vista.getBtnUsoEntrada().setOnAction(e -> {
            Solicitud s = vista.getTblUso().getSelectionModel().getSelectedItem();
            if (s == null) { info("Seleccione", "Seleccione un apartado."); return; }
            try {
                datos.getApartados().registrarEntrada(s, LocalTime.now().withSecond(0).withNano(0));
            } catch (RuntimeException ex) {
                error("No se pudo registrar", ex.getMessage());
            }
            refrescarUso();
        });

        vista.getBtnUsoSalida().setOnAction(e -> {
            Solicitud s = vista.getTblUso().getSelectionModel().getSelectedItem();
            if (s == null) { info("Seleccione", "Seleccione un apartado."); return; }
            pedirTexto("Salida", "Observaciones (equipo dañado, limpieza, etc.; puede dejarlo vacío):").ifPresent(obs -> {
                try {
                    datos.getApartados().registrarSalida(s, LocalTime.now().withSecond(0).withNano(0), obs);
                } catch (RuntimeException ex) {
                    error("No se pudo registrar", ex.getMessage());
                }
            });
            refrescarUso();
        });

        refrescarUso();
    }

    private void refrescarUso() {
        vista.getTblUso().setItems(FXCollections.observableArrayList(
                datos.getApartados().aprobadasDelDia(vista.getDpUsoDia().getValue())));
        vista.getTblUso().refresh();
    }

    // =========================================================================
    //  5. Docentes
    // =========================================================================

    private void inicializarDocentes() {
        configurarTabla(vista.getTblDocentes(), "Aún no hay docentes registrados.");
        asignarColumna(vista.getColDocNum(), Docente::getNumEmpleado);
        asignarColumna(vista.getColDocNombre(), Docente::getNombre);
        asignarColumna(vista.getColDocCorreo(), Docente::getCorreo);

        vista.getBtnDocAgregar().setOnAction(e -> {
            try {
                datos.getCatalogo().agregarDocente(
                        vista.getTfDocNum().getText(),
                        vista.getTfDocNombre().getText(),
                        vista.getTfDocCorreo().getText());
                vista.getTfDocNum().clear();
                vista.getTfDocNombre().clear();
                vista.getTfDocCorreo().clear();
                refrescarDocentes();
            } catch (RuntimeException ex) {
                error("No se pudo agregar", ex.getMessage());
            }
        });

        refrescarDocentes();
    }

    private void refrescarDocentes() {
        vista.getTblDocentes().setItems(FXCollections.observableArrayList(datos.getCatalogo().getDocentes()));
        vista.getTblDocentes().refresh();
    }

    // =========================================================================
    //  6. Espacios y Bloqueos
    // =========================================================================

    private void inicializarEspacios() {
        Catalogo cat = datos.getCatalogo();
        ApartadoService svc = datos.getApartados();

        configurarTabla(vista.getTblEspacios(), "Aún no hay espacios registrados.");
        asignarColumna(vista.getColEspId(), Espacio::getId);
        asignarColumna(vista.getColEspNombre(), Espacio::getNombre);
        asignarColumna(vista.getColEspTipo(), e -> e.getTipo().toString());
        asignarColumna(vista.getColEspEdificio(), Espacio::getUbicacion);
        asignarColumna(vista.getColEspCapacidad(), e -> String.valueOf(e.getCapacidad()));
        asignarColumna(vista.getColEspEquipo(), Espacio::getEquipamiento);
        asignarColumnaEstado(vista.getColEspActivo(), e -> e.isActivo() ? "Sí" : "No");

        vista.getBtnEspActivar().disableProperty().bind(vista.getTblEspacios().getSelectionModel().selectedItemProperty().isNull());
        vista.getBtnEspActivar().setOnAction(e -> {
            Espacio sel = vista.getTblEspacios().getSelectionModel().getSelectedItem();
            if (sel == null) { info("Seleccione", "Seleccione un espacio."); return; }
            sel.setActivo(!sel.isActivo());
            cat.actualizarEstadoActivo(sel);
            refrescarEspacios();
        });

        vista.getCbEspTipo().setItems(FXCollections.observableArrayList(TipoEspacio.values()));
        vista.getCbEspTipo().getSelectionModel().selectFirst();
        vista.getCbEspEdificio().getItems().setAll(Edificios.TODOS);

        vista.getBtnEspAgregar().setOnAction(e -> {
            try {
                int cap;
                try {
                    cap = Integer.parseInt(vista.getTfEspCapacidad().getText().trim());
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("La capacidad debe ser un número entero.");
                }
                if (vista.getCbEspEdificio().getValue() == null) {
                    throw new IllegalArgumentException("Seleccione el edificio.");
                }
                cat.agregarEspacio(
                        vista.getTfEspId().getText(),
                        vista.getTfEspNombre().getText(),
                        vista.getCbEspTipo().getValue(),
                        vista.getCbEspEdificio().getValue(),
                        cap,
                        vista.getTfEspEquipo().getText(),
                        vista.getTfEspResponsable().getText());
                vista.getTfEspId().clear();
                vista.getTfEspNombre().clear();
                vista.getCbEspEdificio().setValue(null);
                vista.getTfEspEquipo().clear();
                vista.getTfEspResponsable().clear();
                vista.getTfEspCapacidad().setText("20");
                refrescarEspacios();
            } catch (RuntimeException ex) {
                error("No se pudo agregar", ex.getMessage());
            }
        });

        vista.getDpBloqFecha().setValue(LocalDate.now());
        vista.getCbBloqInicio().setItems(FXCollections.observableArrayList(horas(ApartadoService.APERTURA, ApartadoService.CIERRE.minusMinutes(30))));
        vista.getCbBloqFin().setItems(FXCollections.observableArrayList(horas(ApartadoService.APERTURA.plusMinutes(30), ApartadoService.CIERRE)));
        vista.getCbBloqInicio().setValue(LocalTime.of(8, 0));
        vista.getCbBloqFin().setValue(LocalTime.of(10, 0));
        filtrarBloq = vincularEdificio(vista.getCbBloqEdificio(), vista.getCbBloqEspacio(), cat.getEspacios());

        vista.getBtnBloqAgregar().setOnAction(e -> {
            try {
                svc.bloquear(
                        vista.getCbBloqEspacio().getValue(),
                        vista.getDpBloqFecha().getValue(),
                        vista.getCbBloqInicio().getValue(),
                        vista.getCbBloqFin().getValue(),
                        vista.getTfBloqMotivo().getText());
                info("Bloqueo registrado", "El horario ya no estará disponible para apartados nuevos.\nLos apartados ya aprobados en ese horario deben revisarse manualmente.");
                vista.getTfBloqMotivo().clear();
            } catch (RuntimeException ex) {
                error("No se pudo bloquear", ex.getMessage());
            }
        });

        refrescarEspacios();
    }

    private void refrescarEspacios() {
        List<Espacio> porEdificio = new ArrayList<>(datos.getCatalogo().getEspacios());
        porEdificio.sort(Comparator.comparingInt(e -> Edificios.TODOS.indexOf(e.getUbicacion())));
        vista.getTblEspacios().setItems(FXCollections.observableArrayList(porEdificio));
        vista.getTblEspacios().refresh();
        if (filtrarBloq != null) filtrarBloq.run();
    }

    // =========================================================================
    //  7. Reportes
    // =========================================================================

    private void inicializarReportes() {
        vista.getDpRepDesde().setValue(LocalDate.now().minusDays(7));
        vista.getDpRepHasta().setValue(LocalDate.now().plusDays(7));
        vista.getBtnRepGenerar().setOnAction(e -> {
            try {
                String rep = datos.getApartados().reporteUso(
                        vista.getDpRepDesde().getValue(),
                        vista.getDpRepHasta().getValue());
                vista.getTaRepSalida().setText(rep);
                Path p = datos.getApartados().exportar(rep, vista.getTfRepNombre().getText(), Path.of("reportes"));
                info("Reporte exportado", "Guardado como:\n" + p.toAbsolutePath());
            } catch (IOException ex) {
                error("Error al exportar", ex.getMessage());
            } catch (RuntimeException ex) {
                error("No se pudo generar", ex.getMessage());
            }
        });
    }

    // =========================================================================
    //  Helpers de UI y Diálogos
    // =========================================================================

    private void evitarSinSeleccion(ToggleGroup grupo) {
        grupo.selectedToggleProperty().addListener((o, anterior, nuevo) -> {
            if (nuevo == null && anterior != null) anterior.setSelected(true);
        });
    }

    private Runnable vincularEdificio(ComboBox<String> cbEdificio, ComboBox<Espacio> cbEspacio, List<Espacio> todos) {
        cbEdificio.getItems().setAll(Edificios.TODOS);
        Runnable filtrar = () -> {
            Espacio previo = cbEspacio.getValue();
            String ed = cbEdificio.getValue();
            List<Espacio> lista = todos.stream()
                    .filter(e -> e.getUbicacion().equals(ed))
                    .collect(Collectors.toList());
            cbEspacio.getItems().setAll(lista);
            if (previo != null && lista.contains(previo)) cbEspacio.setValue(previo);
            else cbEspacio.setValue(lista.isEmpty() ? null : lista.get(0));
        };
        cbEdificio.valueProperty().addListener((o, a, b) -> filtrar.run());
        cbEdificio.getSelectionModel().selectFirst();
        return filtrar;
    }

    private static List<LocalTime> horas(LocalTime desde, LocalTime hasta) {
        List<LocalTime> l = new ArrayList<>();
        for (LocalTime t = desde; !t.isAfter(hasta); t = t.plusMinutes(30)) l.add(t);
        return l;
    }

    private static String capitalizar(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    @SuppressWarnings("deprecation")
    private <T> void configurarTabla(TableView<T> t, String textoVacio) {
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPlaceholder(new Label(textoVacio));
    }

    private <T> void asignarColumna(TableColumn<T, String> col, Function<T, String> f) {
        col.setCellValueFactory(cd -> new SimpleStringProperty(f.apply(cd.getValue())));
    }

    private <T> void asignarColumnaEstado(TableColumn<T, String> col, Function<T, String> f) {
        asignarColumna(col, f);
        col.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(null);
                setGraphic(empty || item == null || item.isBlank() ? null : insignia(item));
            }
        });
    }

    private Label insignia(String texto) {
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
            default -> "ins-azul";
        };
    }

    private void mostrarMensaje(Label l, String tipo, String texto) {
        l.getStyleClass().removeAll("msg", "msg-ok", "msg-error", "msg-info");
        l.getStyleClass().addAll("msg", "msg-" + tipo);
        l.setText(texto);
        l.setVisible(true);
        l.setManaged(true);
    }

    private void info(String titulo, String mensaje) {
        alerta(Alert.AlertType.INFORMATION, titulo, mensaje);
    }

    private void error(String titulo, String mensaje) {
        alerta(Alert.AlertType.ERROR, titulo, mensaje);
    }

    private void alerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert a = new Alert(tipo);
        a.setTitle(titulo);
        a.setHeaderText(titulo);
        a.setContentText(mensaje);
        estilizar(a);
        a.showAndWait();
    }

    private boolean confirmar(String mensaje) {
        ButtonType si = new ButtonType("Sí", ButtonBar.ButtonData.OK_DONE);
        ButtonType no = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, mensaje, si, no);
        a.setTitle("Confirmar");
        a.setHeaderText("¿Está seguro?");
        estilizar(a);
        Optional<ButtonType> r = a.showAndWait();
        return r.isPresent() && r.get() == si;
    }

    private Optional<String> pedirTexto(String titulo, String pregunta) {
        TextInputDialog d = new TextInputDialog();
        d.setTitle(titulo);
        d.setHeaderText(titulo);
        d.setContentText(pregunta);
        estilizar(d);
        return d.showAndWait();
    }

    private void estilizar(Dialog<?> d) {
        if (cssUrl != null) d.getDialogPane().getStylesheets().add(cssUrl);
        d.getDialogPane().setMinWidth(420);
        if (stage != null) d.initOwner(stage);
    }
}
