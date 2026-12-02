package mx.edu.labs.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import mx.edu.labs.model.Docente;
import mx.edu.labs.model.Espacio;
import mx.edu.labs.service.ApartadoService;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/** CU-01 Solicitar apartado, con CU-02 Verificar disponibilidad (include) y CU-03 Resolver conflicto (extend). */
public class SolicitudFormView {
    private final ApartadoService svc;
    private final Sesion sesion;
    private final VBox raiz;
    private final ComboBox<String> cbEdificio = new ComboBox<>();
    private final ComboBox<Espacio> cbLab = new ComboBox<>();
    private final DatePicker dpFecha = new DatePicker(LocalDate.now());
    private final ComboBox<LocalTime> cbIni = new ComboBox<>();
    private final ComboBox<LocalTime> cbFin = new ComboBox<>();
    private final TextField tfMateria = new TextField();
    private final TextField tfGrupo = new TextField();
    private final Spinner<Integer> spAlumnos = new Spinner<>(1, 200, 20);
    private final TextArea taReq = new TextArea();
    private final Label lblResultado = Ui.mensaje();
    private final Label lblInfoLab = new Label();
    private final ComboBox<Docente> cbDocente = new ComboBox<>();
    private final Label lblInfoDoc = new Label();

    public SolicitudFormView(ApartadoService svc, Sesion sesion) {
        this.svc = svc;
        this.sesion = sesion;

        cbDocente.getItems().setAll(svc.getDocentes());
        cbDocente.getSelectionModel().selectFirst();
        cbDocente.setMaxWidth(Double.MAX_VALUE);
        lblInfoDoc.getStyleClass().add("texto-pequeno");
        lblInfoDoc.setWrapText(true);
        cbDocente.valueProperty().addListener((o, a, b) -> actualizarInfoDocente());
        actualizarInfoDocente();

        Ui.vincularEdificio(cbEdificio, cbLab, svc.getEspacios());
        cbIni.getItems().setAll(Ui.horas(ApartadoService.APERTURA, ApartadoService.CIERRE.minusMinutes(30)));
        cbFin.getItems().setAll(Ui.horas(ApartadoService.APERTURA.plusMinutes(30), ApartadoService.CIERRE));
        cbIni.setValue(LocalTime.of(9, 0));
        cbFin.setValue(LocalTime.of(11, 0));
        spAlumnos.setEditable(true);
        taReq.setPromptText("Software o equipo necesario (opcional)");
        taReq.setPrefRowCount(3);
        tfMateria.setPromptText("Ej. Programación Orientada a Objetos");
        tfGrupo.setPromptText("Ej. 3A");
        lblInfoLab.getStyleClass().add("texto-pequeno");
        lblInfoLab.setWrapText(true);
        cbLab.valueProperty().addListener((o, a, b) -> actualizarInfoLab());
        actualizarInfoLab();

        VBox cDocente = Ui.campo("Docente que solicita el apartado", cbDocente);
        cDocente.getChildren().add(lblInfoDoc);
        VBox cEspacio = Ui.campo("Espacio", cbLab);
        cEspacio.getChildren().add(lblInfoLab);

        GridPane g = new GridPane();
        g.setHgap(18);
        g.setVgap(16);
        for (int i = 0; i < 3; i++) {
            ColumnConstraints c = new ColumnConstraints();
            c.setPercentWidth(100.0 / 3);
            c.setHgrow(Priority.ALWAYS);
            g.getColumnConstraints().add(c);
        }
        g.add(cDocente, 0, 0, 3, 1);
        g.add(Ui.campo("Edificio", cbEdificio), 0, 1);
        g.add(cEspacio, 1, 1, 2, 1);
        g.add(Ui.campo("Fecha", dpFecha), 0, 2);
        g.add(Ui.campo("Hora de inicio", cbIni), 1, 2);
        g.add(Ui.campo("Hora de fin", cbFin), 2, 2);
        g.add(Ui.campo("Número de alumnos", spAlumnos), 0, 3);
        g.add(Ui.campo("Materia", tfMateria), 1, 3);
        g.add(Ui.campo("Grupo", tfGrupo), 2, 3);
        g.add(Ui.campo("Requerimientos", taReq), 0, 4, 3, 1);

        Button btnVerificar = new Button("Verificar disponibilidad");
        Button btnEnviar = Ui.primario("Enviar solicitud");
        btnEnviar.setDefaultButton(true);
        btnVerificar.setOnAction(e -> verificar());
        btnEnviar.setOnAction(e -> enviar());
        HBox botones = new HBox(10, btnVerificar, btnEnviar);
        botones.setAlignment(Pos.CENTER_LEFT);

        VBox tarjeta = Ui.tarjeta(Ui.seccion("Datos del apartado"), g, botones);
        tarjeta.setMaxWidth(1100);
        lblResultado.setMaxWidth(1100);

        raiz = Ui.pagina("Solicitar apartado de espacio",
                "Elija al docente: sus datos se toman del registro de docentes. Verifique la disponibilidad antes de enviar; el jefe de laboratorio aprobará la solicitud.",
                tarjeta, lblResultado);
    }

    public Node getRoot() { return raiz; }

    private void actualizarInfoDocente() {
        Docente d = cbDocente.getValue();
        lblInfoDoc.setText(d == null ? "No hay docentes registrados. El jefe de laboratorio debe agregarlos en la pestaña Docentes."
                : "Núm. de empleado: " + d.getNumEmpleado() + (d.getCorreo().isBlank() ? "" : " · Correo: " + d.getCorreo()));
    }

    private void actualizarInfoLab() {
        Espacio l = cbLab.getValue();
        lblInfoLab.setText(l == null ? "" : "Capacidad: " + l.getCapacidad() + " · " + l.getEquipamiento());
    }

    private int alumnos() {
        try {
            spAlumnos.increment(0); // fuerza a confirmar el texto escrito
            return spAlumnos.getValue();
        } catch (RuntimeException ex) {
            return 0;
        }
    }

    private void verificar() {
        List<String> e = svc.validar(cbLab.getValue(), dpFecha.getValue(), cbIni.getValue(), cbFin.getValue(), alumnos(), null);
        if (e.isEmpty()) {
            Ui.mostrar(lblResultado, "ok", "✔ Disponible: puede enviar la solicitud.");
        } else {
            mostrarConflicto(e);
        }
    }

    private void mostrarConflicto(List<String> errores) {
        StringBuilder sb = new StringBuilder("✖ No se puede apartar:\n• " + String.join("\n• ", errores));
        LocalTime ini = cbIni.getValue(), fin = cbFin.getValue();
        if (ini != null && fin != null && fin.isAfter(ini)) {
            List<LocalTime> sug = svc.sugerirHorarios(cbLab.getValue(), dpFecha.getValue(), alumnos(), Duration.between(ini, fin));
            sb.append("\n\nHorarios libres sugeridos ese día (inicio, misma duración): ");
            sb.append(sug.isEmpty() ? "ninguno. Pruebe otro día u otro espacio."
                    : sug.stream().map(LocalTime::toString).collect(Collectors.joining(", ")));
        }
        Ui.mostrar(lblResultado, "error", sb.toString());
    }

    private void enviar() {
        if (cbDocente.getValue() == null) {
            Ui.mostrar(lblResultado, "error", "✖ Seleccione al docente que solicita el apartado.");
            return;
        }
        try {
            var s = svc.solicitar(cbLab.getValue(), cbDocente.getValue(), tfMateria.getText(), tfGrupo.getText(), alumnos(),
                    dpFecha.getValue(), cbIni.getValue(), cbFin.getValue(), taReq.getText());
            Ui.mostrar(lblResultado, "ok", "✔ Solicitud #" + s.getId() + " enviada. Queda PENDIENTE de aprobación del jefe de espacio.");
            tfMateria.clear();
            tfGrupo.clear();
            taReq.clear();
        } catch (IllegalArgumentException ex) {
            mostrarConflicto(List.of(ex.getMessage().split("\n")));
        } catch (RuntimeException ex) {
            // Errores de base de datos: se muestran en pantalla en lugar de perderse en la consola.
            Ui.mostrar(lblResultado, "error", "✖ No se pudo guardar la solicitud: " + ex.getMessage());
        }
    }
}
