package mx.edu.labs.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import mx.edu.labs.model.EstadoSolicitud;
import mx.edu.labs.model.Rol;
import mx.edu.labs.model.Solicitud;
import mx.edu.labs.service.ApartadoService;

import java.util.List;
import java.util.stream.Collectors;

/** CU-04 Aprobar/rechazar solicitudes (jefe); el auxiliar solo las consulta. */
public class SolicitudesView {
    private final ApartadoService svc;
    private final Sesion sesion;
    private final VBox raiz;
    private final TableView<Solicitud> tabla = new TableView<>();
    private final ComboBox<Object> cbEstado = new ComboBox<>();
    private final Label nTotal = new Label("0");
    private final Label nPendientes = new Label("0");
    private final Label nAprobadas = new Label("0");

    public SolicitudesView(ApartadoService svc, Sesion sesion) {
        this.svc = svc;
        this.sesion = sesion;

        cbEstado.getItems().add("Todos");
        cbEstado.getItems().addAll((Object[]) EstadoSolicitud.values());
        cbEstado.getSelectionModel().selectFirst();
        cbEstado.setPrefWidth(200);
        cbEstado.valueProperty().addListener((o, a, b) -> refrescar());

        Ui.configurar(tabla, "No hay solicitudes para mostrar.");
        tabla.getColumns().addAll(
                Ui.<Solicitud>col("#", 40, s -> String.valueOf(s.getId())),
                Ui.<Solicitud>col("Espacio", 150, s -> s.getEspacio().getNombre()),
                Ui.<Solicitud>col("Docente", 150, s -> s.getDocente().getNombre()),
                Ui.<Solicitud>col("Materia", 170, Solicitud::getMateria),
                Ui.<Solicitud>col("Grupo", 55, Solicitud::getGrupo),
                Ui.<Solicitud>col("Alumnos", 65, s -> String.valueOf(s.getAlumnos())),
                Ui.<Solicitud>col("Fecha", 90, s -> s.getFecha().toString()),
                Ui.<Solicitud>col("Horario", 100, s -> s.getHoraInicio() + " - " + s.getHoraFin()),
                Ui.<Solicitud>colEstado("Estado", 100, s -> s.getEstado().toString()),
                Ui.<Solicitud>col("Motivo de rechazo", 160, Solicitud::getMotivoRechazo));
        VBox.setVgrow(tabla, Priority.ALWAYS);

        HBox acciones = new HBox(10);
        acciones.setAlignment(Pos.CENTER_LEFT);
        var sinSeleccion = tabla.getSelectionModel().selectedItemProperty().isNull();
        if (sesion.rol() == Rol.JEFE_LABORATORIO) {
            Button ap = Ui.exito("✔  Aprobar");
            Button re = Ui.peligro("✖  Rechazar…");
            ap.setOnAction(e -> aprobar());
            re.setOnAction(e -> rechazar());
            ap.disableProperty().bind(sinSeleccion);
            re.disableProperty().bind(sinSeleccion);
            acciones.getChildren().addAll(ap, re);
            Label ayuda = new Label("Seleccione una solicitud de la tabla para habilitar las acciones.");
            ayuda.getStyleClass().add("texto-pequeno");
            acciones.getChildren().add(ayuda);
        }

        HBox indicadores = new HBox(14, Ui.stat(nTotal, "Total"), Ui.stat(nPendientes, "Pendientes"), Ui.stat(nAprobadas, "Aprobadas"));
        Region relleno = new Region();
        HBox.setHgrow(relleno, Priority.ALWAYS);
        indicadores.getChildren().addAll(relleno, Ui.campo("Filtrar por estado", cbEstado));
        indicadores.setAlignment(Pos.BOTTOM_LEFT);

        boolean jefe = sesion.rol() == Rol.JEFE_LABORATORIO;
        raiz = Ui.pagina("Solicitudes de apartado",
                jefe ? "Revise, apruebe o rechace las solicitudes de los docentes." : "Consulte el estado de las solicitudes. La aprobación la realiza el jefe de laboratorio.",
                indicadores, tabla, acciones);
        refrescar();
    }

    public Node getRoot() { return raiz; }

    private void refrescar() {
        List<Solicitud> base = svc.getSolicitudes();
        nTotal.setText(String.valueOf(base.size()));
        nPendientes.setText(String.valueOf(base.stream().filter(s -> s.getEstado() == EstadoSolicitud.PENDIENTE).count()));
        nAprobadas.setText(String.valueOf(base.stream().filter(s -> s.getEstado() == EstadoSolicitud.APROBADA).count()));
        Object filtro = cbEstado.getValue();
        if (filtro instanceof EstadoSolicitud e)
            base = base.stream().filter(s -> s.getEstado() == e).collect(Collectors.toList());
        tabla.setItems(FXCollections.observableArrayList(base));
        tabla.refresh();
    }

    private Solicitud seleccion() {
        Solicitud s = tabla.getSelectionModel().getSelectedItem();
        if (s == null) Ui.info("Seleccione", "Seleccione una solicitud de la tabla.");
        return s;
    }

    private void aprobar() {
        Solicitud s = seleccion();
        if (s == null) return;
        try {
            svc.aprobar(s);
            Ui.info("Aprobada", "Solicitud #" + s.getId() + " aprobada.");
        } catch (RuntimeException ex) {
            Ui.error("No se pudo aprobar", ex.getMessage());
        }
        refrescar();
    }

    private void rechazar() {
        Solicitud s = seleccion();
        if (s == null) return;
        Ui.pedirTexto("Rechazar solicitud", "Motivo del rechazo:").ifPresent(m -> {
            try {
                svc.rechazar(s, m);
            } catch (RuntimeException ex) {
                Ui.error("No se pudo rechazar", ex.getMessage());
            }
        });
        refrescar();
    }
}
