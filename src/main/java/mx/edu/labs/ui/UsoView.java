package mx.edu.labs.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.beans.binding.Bindings;
import mx.edu.labs.model.EstadoSolicitud;
import mx.edu.labs.model.Solicitud;
import mx.edu.labs.service.ApartadoService;

import java.time.LocalDate;
import java.time.LocalTime;

/** CU-09 Registrar uso del espacio (entrada, salida o "No se presentó"). Auxiliar y jefe. */
public class UsoView {
    private final ApartadoService svc;
    private final VBox raiz;
    private final TableView<Solicitud> tabla = new TableView<>();
    private final DatePicker dpDia = new DatePicker(LocalDate.now());

    public UsoView(ApartadoService svc) {
        this.svc = svc;
        dpDia.setPrefWidth(190);
        dpDia.valueProperty().addListener((o, a, b) -> refrescar());

        Ui.configurar(tabla, "No hay apartados aprobados para este día.");
        tabla.getColumns().addAll(
                Ui.<Solicitud>col("#", 40, s -> String.valueOf(s.getId())),
                Ui.<Solicitud>col("Espacio", 150, s -> s.getEspacio().getNombre()),
                Ui.<Solicitud>col("Docente", 150, s -> s.getDocente().getNombre()),
                Ui.<Solicitud>col("Materia", 170, Solicitud::getMateria),
                Ui.<Solicitud>col("Horario", 100, s -> s.getHoraInicio() + " - " + s.getHoraFin()),
                Ui.<Solicitud>col("Entrada", 70, s -> s.getUso() == null || s.getUso().getHoraEntrada() == null ? "—" : s.getUso().getHoraEntrada().toString()),
                Ui.<Solicitud>col("Salida", 70, s -> s.getUso() == null || s.getUso().getHoraSalida() == null ? "—" : s.getUso().getHoraSalida().toString()),
                Ui.<Solicitud>colEstado("Estado", 115, s -> s.getEstado().toString()),
                Ui.<Solicitud>col("Observaciones", 170, s -> s.getUso() == null ? "" : s.getUso().getObservaciones()));
        VBox.setVgrow(tabla, Priority.ALWAYS);

        Button btnEntrada = Ui.exito("Registrar entrada (ahora)");
        Button btnSalida = Ui.primario("Registrar salida (ahora)…");
        Button btnNoSePresento = Ui.peligro("No se presentó");
        var seleccionado = tabla.getSelectionModel().selectedItemProperty();
        var noAprobada = Bindings.createBooleanBinding(
                () -> seleccionado.get() == null || seleccionado.get().getEstado() != EstadoSolicitud.APROBADA, seleccionado);
        var noSePresentoSel = Bindings.createBooleanBinding(
                () -> seleccionado.get() == null || seleccionado.get().getEstado() == EstadoSolicitud.NO_SE_PRESENTO, seleccionado);
        btnEntrada.disableProperty().bind(noAprobada);
        btnNoSePresento.disableProperty().bind(noAprobada);
        btnSalida.disableProperty().bind(noSePresentoSel);
        btnNoSePresento.setOnAction(e -> {
            Solicitud s = tabla.getSelectionModel().getSelectedItem();
            if (s == null) { Ui.info("Seleccione", "Seleccione un apartado."); return; }
            if (!Ui.confirmar("¿Registrar que " + s.getDocente().getNombre() + " no se presentó al apartado #" + s.getId() + "?\nEl horario quedará libre.")) return;
            try {
                svc.marcarNoSePresento(s);
            } catch (RuntimeException ex) {
                Ui.error("No se pudo registrar", ex.getMessage());
            }
            refrescar();
        });
        btnEntrada.setOnAction(e -> {
            Solicitud s = tabla.getSelectionModel().getSelectedItem();
            if (s == null) { Ui.info("Seleccione", "Seleccione un apartado."); return; }
            try {
                svc.registrarEntrada(s, LocalTime.now().withSecond(0).withNano(0));
            } catch (RuntimeException ex) {
                Ui.error("No se pudo registrar", ex.getMessage());
            }
            refrescar();
        });
        btnSalida.setOnAction(e -> {
            Solicitud s = tabla.getSelectionModel().getSelectedItem();
            if (s == null) { Ui.info("Seleccione", "Seleccione un apartado."); return; }
            Ui.pedirTexto("Salida", "Observaciones (equipo dañado, limpieza, etc.; puede dejarlo vacío):").ifPresent(obs -> {
                try {
                    svc.registrarSalida(s, LocalTime.now().withSecond(0).withNano(0), obs);
                } catch (RuntimeException ex) {
                    Ui.error("No se pudo registrar", ex.getMessage());
                }
            });
            refrescar();
        });
        Label ayuda = new Label("Seleccione un apartado de la tabla para registrar su entrada, su salida o que no se presentó.");
        ayuda.getStyleClass().add("texto-pequeno");
        HBox acciones = new HBox(10, btnEntrada, btnSalida, btnNoSePresento, ayuda);
        acciones.setAlignment(Pos.CENTER_LEFT);

        raiz = Ui.pagina("Registro de uso (bitácora)", "Anote la hora real de entrada y salida de cada apartado aprobado, o marque que el docente no se presentó.",
                Ui.tarjeta(Ui.campo("Día", dpDia)), tabla, acciones);
        refrescar();
    }

    public Node getRoot() { return raiz; }

    private void refrescar() {
        tabla.setItems(FXCollections.observableArrayList(svc.aprobadasDelDia(dpDia.getValue())));
        tabla.refresh();
    }
}
