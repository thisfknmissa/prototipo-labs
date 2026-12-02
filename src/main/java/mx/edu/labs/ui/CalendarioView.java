package mx.edu.labs.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import mx.edu.labs.model.Espacio;
import mx.edu.labs.service.ApartadoService;
import mx.edu.labs.service.Franja;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

/** CU-06 Consultar calendario semanal de un espacio. */
public class CalendarioView {
    private static final Locale ES = Locale.of("es", "MX");

    private final ApartadoService svc;
    private final VBox raiz;
    private final ComboBox<String> cbEdificio = new ComboBox<>();
    private final ComboBox<Espacio> cbLab = new ComboBox<>();
    private final DatePicker dpFecha = new DatePicker(LocalDate.now());
    private final GridPane grid = new GridPane();
    private final Label lblSemana = new Label();

    public CalendarioView(ApartadoService svc) {
        this.svc = svc;
        cbLab.setPrefWidth(300);
        Ui.vincularEdificio(cbEdificio, cbLab, svc.getEspacios());
        cbEdificio.setPrefWidth(190);
        dpFecha.setPrefWidth(170);

        Button anterior = new Button("◀");
        Button hoy = new Button("Hoy");
        Button siguiente = new Button("▶");
        anterior.setOnAction(e -> dpFecha.setValue(dpFecha.getValue().minusWeeks(1)));
        siguiente.setOnAction(e -> dpFecha.setValue(dpFecha.getValue().plusWeeks(1)));
        hoy.setOnAction(e -> dpFecha.setValue(LocalDate.now()));
        cbLab.valueProperty().addListener((o, a, b) -> pintar());
        dpFecha.valueProperty().addListener((o, a, b) -> pintar());

        lblSemana.getStyleClass().add("titulo-seccion");
        HBox navegacion = new HBox(6, anterior, hoy, siguiente);
        navegacion.setAlignment(Pos.CENTER_LEFT);
        VBox cNav = Ui.campo("Semana", navegacion);

        Region relleno = new Region();
        HBox.setHgrow(relleno, Priority.ALWAYS);
        HBox leyenda = new HBox(16, chip("Aprobado", "cal-aprobada"), chip("Pendiente", "cal-pendiente"),
                chip("Bloqueado", "cal-bloqueo"), chip("Libre", "cal-celda"));
        leyenda.setAlignment(Pos.CENTER_RIGHT);

        HBox barra = new HBox(18, Ui.campo("Edificio", cbEdificio), Ui.campo("Espacio", cbLab), Ui.campo("Semana de", dpFecha), cNav, relleno, leyenda);
        barra.setAlignment(Pos.BOTTOM_LEFT);
        VBox tarjetaBarra = Ui.tarjeta(barra);

        grid.setHgap(1);
        grid.setVgap(1);
        grid.getStyleClass().add("cal-contenedor");
        VBox.setVgrow(grid, Priority.ALWAYS);

        raiz = Ui.pagina("Calendario semanal", "Consulte la disponibilidad de cada espacio. Cada franja ocupada muestra quién la reservó.",
                tarjetaBarra, lblSemana, grid);
        pintar();
    }

    public Node getRoot() { return raiz; }

    private Node chip(String texto, String claseColor) {
        Label punto = new Label();
        punto.getStyleClass().addAll("leyenda-punto", claseColor);
        Label t = new Label(texto);
        t.getStyleClass().add("texto-pequeno");
        HBox h = new HBox(6, punto, t);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    private void pintar() {
        grid.getChildren().clear();
        grid.getColumnConstraints().clear();
        grid.getRowConstraints().clear();
        Espacio lab = cbLab.getValue();
        LocalDate ref = dpFecha.getValue();
        if (lab == null || ref == null) return;
        LocalDate lunes = ref.with(DayOfWeek.MONDAY);
        DateTimeFormatter corto = DateTimeFormatter.ofPattern("d MMM", ES);
        lblSemana.setText("Semana del " + lunes.format(corto) + " al " + lunes.plusDays(5).format(corto) + " · " + lab.getNombre());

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
                for (Franja f : svc.franjas(lab, dia))
                    if (f.traslapa(h, h.plusHours(1))) {
                        ocupada = f;
                        if (f.tipo().equals("BLOQUEO")) break;
                    }
                String clase = "cal-celda", texto = "";
                if (ocupada != null) {
                    clase = switch (ocupada.tipo()) {
                        case "APROBADA" -> "cal-aprobada";
                        case "PENDIENTE" -> "cal-pendiente";
                        default -> "cal-bloqueo";
                    };
                    // El texto va solo en la primera hora de la franja; las demás quedan coloreadas.
                    if (!ocupada.inicio().isBefore(h))
                        texto = ocupada.texto() + "\n" + ocupada.inicio() + " – " + ocupada.fin();
                }
                Label c = celda(texto, "cal-celda");
                if (!clase.equals("cal-celda")) c.getStyleClass().add(clase);
                grid.add(c, d + 1, fila);
            }
            fila++;
        }
    }

    private static String capitalizar(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private Label celda(String texto, String clase) {
        Label l = new Label(texto);
        l.getStyleClass().add(clase);
        l.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        l.setWrapText(true);
        l.setMinHeight(0);
        GridPane.setFillWidth(l, true);
        GridPane.setFillHeight(l, true);
        return l;
    }
}
