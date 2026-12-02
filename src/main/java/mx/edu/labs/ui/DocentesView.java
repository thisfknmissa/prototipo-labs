package mx.edu.labs.ui;

import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import mx.edu.labs.model.Docente;
import mx.edu.labs.service.Catalogo;

/** Registro de docentes. Sus datos los toma el personal de laboratorio al solicitar apartados (el docente no usa el sistema). */
public class DocentesView {
    private final Catalogo cat;
    private final VBox raiz;
    private final TableView<Docente> tabla = new TableView<>();

    public DocentesView(Catalogo cat) {
        this.cat = cat;

        Ui.configurar(tabla, "Aún no hay docentes registrados.");
        tabla.setPrefHeight(320);
        tabla.getColumns().addAll(
                Ui.<Docente>col("Núm. de empleado", 140, Docente::getNumEmpleado),
                Ui.<Docente>col("Nombre", 260, Docente::getNombre),
                Ui.<Docente>col("Correo", 240, Docente::getCorreo));
        VBox.setVgrow(tabla, Priority.ALWAYS);
        VBox tarjetaLista = Ui.tarjeta(Ui.seccion("Docentes registrados"), tabla);

        TextField tfNum = new TextField(), tfNom = new TextField(), tfCorreo = new TextField();
        tfNum.setPromptText("Ej. D010");
        Button btnAdd = Ui.primario("Agregar docente");
        btnAdd.setOnAction(e -> {
            try {
                cat.agregarDocente(tfNum.getText(), tfNom.getText(), tfCorreo.getText());
                tfNum.clear(); tfNom.clear(); tfCorreo.clear();
                refrescar();
            } catch (RuntimeException ex) {
                Ui.error("No se pudo agregar", ex.getMessage());
            }
        });
        GridPane g = new GridPane();
        g.setHgap(18);
        g.setVgap(14);
        for (int i = 0; i < 3; i++) {
            ColumnConstraints c = new ColumnConstraints();
            c.setPercentWidth(100.0 / 3);
            c.setHgrow(Priority.ALWAYS);
            g.getColumnConstraints().add(c);
        }
        g.add(Ui.campo("Núm. de empleado", tfNum), 0, 0);
        g.add(Ui.campo("Nombre", tfNom), 1, 0);
        g.add(Ui.campo("Correo", tfCorreo), 2, 0);
        VBox tarjetaNuevo = Ui.tarjeta(Ui.seccion("Nuevo docente"), g, btnAdd);

        raiz = Ui.pagina("Docentes", "Registro de docentes. El personal de laboratorio elige aquí al docente al solicitar un apartado.",
                tarjetaLista, tarjetaNuevo);
        refrescar();
    }

    public Node getRoot() { return raiz; }

    private void refrescar() {
        tabla.setItems(FXCollections.observableArrayList(cat.getDocentes()));
        tabla.refresh();
    }
}
