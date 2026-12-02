package mx.edu.labs.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import mx.edu.labs.service.ApartadoService;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;

/** CU-10 Generar reportes de uso; muestra en pantalla y exporta a TXT con fecha y hora en el nombre. */
public class ReportesView {
    private final ApartadoService svc;
    private final VBox raiz;
    private final TextArea area = new TextArea();

    public ReportesView(ApartadoService svc) {
        this.svc = svc;
        DatePicker desde = new DatePicker(LocalDate.now().minusDays(7));
        DatePicker hasta = new DatePicker(LocalDate.now().plusDays(7));
        TextField nombre = new TextField("UsoLaboratorios");
        nombre.setPrefWidth(220);
        Button btn = Ui.primario("Generar y exportar TXT");

        area.setEditable(false);
        area.setPromptText("Aquí aparecerá el reporte al generarlo.");
        area.setStyle("-fx-font-family:'Consolas','DejaVu Sans Mono',monospace; -fx-font-size:13px;");
        VBox.setVgrow(area, Priority.ALWAYS);
        area.setPrefHeight(420);

        btn.setOnAction(e -> {
            try {
                String rep = svc.reporteUso(desde.getValue(), hasta.getValue());
                area.setText(rep);
                Path p = svc.exportar(rep, nombre.getText(), Path.of("reportes"));
                Ui.info("Reporte exportado", "Guardado como:\n" + p.toAbsolutePath());
            } catch (IOException ex) {
                Ui.error("Error al exportar", ex.getMessage());
            } catch (RuntimeException ex) {
                Ui.error("No se pudo generar", ex.getMessage());
            }
        });

        HBox filtros = new HBox(16, Ui.campo("Desde", desde), Ui.campo("Hasta", hasta), Ui.campo("Nombre base del archivo", nombre), btn);
        filtros.setAlignment(Pos.BOTTOM_LEFT);

        raiz = Ui.pagina("Reporte de uso de espacios", "Elija el periodo; el reporte se muestra aquí y se guarda como archivo de texto.",
                Ui.tarjeta(filtros), area);
    }

    public Node getRoot() { return raiz; }
}
