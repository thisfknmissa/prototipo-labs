package mx.edu.labs.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import mx.edu.labs.model.Edificios;
import mx.edu.labs.model.Espacio;
import mx.edu.labs.model.TipoEspacio;
import mx.edu.labs.service.ApartadoService;
import mx.edu.labs.service.Catalogo;

import java.time.LocalDate;
import java.time.LocalTime;

/** Catálogo de espacios (laboratorios, salones y otros) y, si se recibe el servicio de apartados, bloqueo de horarios. */
public class EspaciosView {
    private final Catalogo cat;
    private final ApartadoService svc; // puede ser null
    private final VBox raiz;
    private final TableView<Espacio> tabla = new TableView<>();
    private final ComboBox<String> cbEdifBloq = new ComboBox<>();
    private final ComboBox<Espacio> cbBloq = new ComboBox<>();
    private Runnable filtrarBloq;

    /** Opciones de la lista desplegable de Edificio. */
    private static final String[] UBICACIONES = Edificios.TODOS.toArray(new String[0]);
    private final ComboBox<String> cbUbi = new ComboBox<>();

    public EspaciosView(Catalogo cat, ApartadoService svc) {
        this.cat = cat;
        this.svc = svc;

        Ui.configurar(tabla, "Aún no hay espacios registrados.");
        tabla.setPrefHeight(300);
        tabla.getColumns().addAll(
                Ui.<Espacio>col("Clave", 60, Espacio::getId),
                Ui.<Espacio>col("Nombre", 190, Espacio::getNombre),
                Ui.<Espacio>col("Tipo", 100, e -> e.getTipo().toString()),
                Ui.<Espacio>col("Edificio", 150, Espacio::getUbicacion),
                Ui.<Espacio>col("Capacidad", 80, e -> String.valueOf(e.getCapacidad())),
                Ui.<Espacio>col("Equipamiento", 200, Espacio::getEquipamiento),
                Ui.<Espacio>colEstado("Activo", 70, e -> e.isActivo() ? "Sí" : "No"));
        Button btnActivo = new Button("Activar / desactivar seleccionado");
        btnActivo.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());
        btnActivo.setOnAction(e -> {
            Espacio sel = tabla.getSelectionModel().getSelectedItem();
            if (sel == null) { Ui.info("Seleccione", "Seleccione un espacio."); return; }
            sel.setActivo(!sel.isActivo());
            cat.actualizarEstadoActivo(sel);
            refrescar();
        });
        VBox tarjetaLista = Ui.tarjeta(Ui.seccion("Espacios registrados"), tabla, btnActivo);

        // ---- Nuevo espacio
        TextField tfId = new TextField(), tfNom = new TextField(), tfCap = new TextField("20"),
                tfEq = new TextField(), tfResp = new TextField();
        tfId.setPromptText("Ej. LC3");
        ComboBox<TipoEspacio> cbTipo = new ComboBox<>(FXCollections.observableArrayList(TipoEspacio.values()));
        cbTipo.getSelectionModel().selectFirst();
        cbUbi.getItems().addAll(UBICACIONES);
        cbUbi.setPromptText("Seleccione el edificio");
        cbUbi.setMaxWidth(Double.MAX_VALUE);
        Button btnAgregar = Ui.primario("Agregar espacio");
        btnAgregar.setOnAction(e -> {
            try {
                int cap;
                try {
                    cap = Integer.parseInt(tfCap.getText().trim());
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("La capacidad debe ser un número entero.");
                }
                if (cbUbi.getValue() == null) throw new IllegalArgumentException("Seleccione el edificio.");
                cat.agregarEspacio(tfId.getText(), tfNom.getText(), cbTipo.getValue(), cbUbi.getValue(), cap, tfEq.getText(), tfResp.getText());
                tfId.clear(); tfNom.clear(); cbUbi.setValue(null); tfEq.clear(); tfResp.clear(); tfCap.setText("20");
                refrescar();
            } catch (RuntimeException ex) {
                Ui.error("No se pudo agregar", ex.getMessage());
            }
        });
        GridPane g = rejilla(3);
        g.add(Ui.campo("Clave", tfId), 0, 0);
        g.add(Ui.campo("Nombre", tfNom), 1, 0);
        g.add(Ui.campo("Tipo", cbTipo), 2, 0);
        g.add(Ui.campo("Edificio", cbUbi), 0, 1);
        g.add(Ui.campo("Capacidad", tfCap), 1, 1);
        g.add(Ui.campo("Responsable", tfResp), 2, 1);
        g.add(Ui.campo("Equipamiento", tfEq), 0, 2, 3, 1);
        VBox tarjetaNuevo = Ui.tarjeta(Ui.seccion("Nuevo espacio"), g, btnAgregar);
        tarjetaNuevo.setAlignment(Pos.TOP_LEFT);

        raiz = Ui.pagina("Espacios: laboratorios, salones y otros",
                "El catálogo se comparte con los demás módulos: lo que agregue aquí también lo verán las coordinaciones.",
                tarjetaLista, tarjetaNuevo);

        // ---- Bloqueo de horarios (solo con el servicio de apartados)
        if (svc != null) {
            DatePicker dpB = new DatePicker(LocalDate.now());
            ComboBox<LocalTime> ini = new ComboBox<>(FXCollections.observableArrayList(Ui.horas(ApartadoService.APERTURA, ApartadoService.CIERRE.minusMinutes(30))));
            ComboBox<LocalTime> fin = new ComboBox<>(FXCollections.observableArrayList(Ui.horas(ApartadoService.APERTURA.plusMinutes(30), ApartadoService.CIERRE)));
            ini.setValue(LocalTime.of(8, 0));
            fin.setValue(LocalTime.of(10, 0));
            TextField tfMot = new TextField();
            tfMot.setPromptText("Mantenimiento, evento…");
            Button btnBloq = Ui.peligro("Bloquear horario");
            btnBloq.setOnAction(e -> {
                try {
                    svc.bloquear(cbBloq.getValue(), dpB.getValue(), ini.getValue(), fin.getValue(), tfMot.getText());
                    Ui.info("Bloqueo registrado", "El horario ya no estará disponible para apartados nuevos.\nLos apartados ya aprobados en ese horario deben revisarse manualmente.");
                    tfMot.clear();
                } catch (RuntimeException ex) {
                    Ui.error("No se pudo bloquear", ex.getMessage());
                }
            });
            filtrarBloq = Ui.vincularEdificio(cbEdifBloq, cbBloq, cat.getEspacios());
            GridPane gb = rejilla(4);
            gb.add(Ui.campo("Edificio", cbEdifBloq), 0, 0);
            gb.add(Ui.campo("Espacio", cbBloq), 1, 0, 2, 1);
            gb.add(Ui.campo("Fecha", dpB), 3, 0);
            gb.add(Ui.campo("Motivo", tfMot), 0, 1, 2, 1);
            gb.add(Ui.campo("Desde", ini), 2, 1);
            gb.add(Ui.campo("Hasta", fin), 3, 1);
            raiz.getChildren().add(Ui.tarjeta(Ui.seccion("Bloquear horario de un espacio"),
                    Ui.suave("Use un bloqueo para impedir apartados nuevos en ese horario (mantenimiento, eventos, etc.)."), gb, btnBloq));
        }
        refrescar();
    }

    private static GridPane rejilla(int columnas) {
        GridPane g = new GridPane();
        g.setHgap(18);
        g.setVgap(14);
        for (int i = 0; i < columnas; i++) {
            ColumnConstraints c = new ColumnConstraints();
            c.setPercentWidth(100.0 / columnas);
            c.setHgrow(Priority.ALWAYS);
            g.getColumnConstraints().add(c);
        }
        return g;
    }

    public Node getRoot() { return raiz; }

    private void refrescar() {
        // Los espacios se muestran separados por edificio (en el orden de Edificios.TODOS).
        var porEdificio = new java.util.ArrayList<>(cat.getEspacios());
        porEdificio.sort(java.util.Comparator.comparingInt(e -> Edificios.TODOS.indexOf(e.getUbicacion())));
        tabla.setItems(FXCollections.observableArrayList(porEdificio));
        tabla.refresh();
        if (filtrarBloq != null) filtrarBloq.run();
    }
}
