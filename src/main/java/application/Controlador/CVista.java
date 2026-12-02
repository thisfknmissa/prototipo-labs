package application.Controlador;

import application.Modelo.Docente;
import application.Modelo.Espacio;
import application.Modelo.Solicitud;
import application.Modelo.TipoEspacio;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.time.LocalTime;

/**
 * Controlador de vista FXML (MVC): expone los controles declarados en Vista.fxml
 * para que CPrincipal coordine eventos, tablas y modelo.
 */
public class CVista {

    @FXML private StackPane rootStack;
    @FXML private StackPane paneInicio;
    @FXML private ImageView imgLogoInicio;
    @FXML private Button btnInicioIngresar;
    @FXML private Button btnInicioAyuda;
    @FXML private Button btnInicioSalir;
    @FXML private Label lblSugerencia;

    @FXML private StackPane paneLogin;
    @FXML private ToggleButton tbRolJefe;
    @FXML private ToggleButton tbRolAuxiliar;
    @FXML private Button btnLoginEntrar;
    @FXML private Button btnLoginVolver;

    @FXML private BorderPane panePrincipal;
    @FXML private ToggleButton btnNavCalendario;
    @FXML private ToggleButton btnNavSolicitar;
    @FXML private ToggleButton btnNavSolicitudes;
    @FXML private ToggleButton btnNavUso;
    @FXML private ToggleButton btnNavDocentes;
    @FXML private ToggleButton btnNavEspacios;
    @FXML private ToggleButton btnNavReportes;
    @FXML private Label lblUsuarioNombre;
    @FXML private Label lblUsuarioRol;
    @FXML private Button btnCambiarRol;

    // --- Calendario ---
    @FXML private VBox viewCalendario;
    @FXML private ComboBox<String> cbCalEdificio;
    @FXML private ComboBox<Espacio> cbCalEspacio;
    @FXML private DatePicker dpCalFecha;
    @FXML private Button btnCalAnterior;
    @FXML private Button btnCalHoy;
    @FXML private Button btnCalSiguiente;
    @FXML private Label lblCalSemana;
    @FXML private GridPane gridCalendario;

    // --- Solicitar apartado ---
    @FXML private VBox viewSolicitar;
    @FXML private ComboBox<Docente> cbSolDocente;
    @FXML private Label lblSolInfoDocente;
    @FXML private ComboBox<String> cbSolEdificio;
    @FXML private ComboBox<Espacio> cbSolEspacio;
    @FXML private Label lblSolInfoEspacio;
    @FXML private DatePicker dpSolFecha;
    @FXML private ComboBox<LocalTime> cbSolInicio;
    @FXML private ComboBox<LocalTime> cbSolFin;
    @FXML private Spinner<Integer> spSolAlumnos;
    @FXML private TextField tfSolMateria;
    @FXML private TextField tfSolGrupo;
    @FXML private TextArea taSolReq;
    @FXML private Button btnSolVerificar;
    @FXML private Button btnSolEnviar;
    @FXML private Label lblSolResultado;

    // --- Solicitudes ---
    @FXML private VBox viewSolicitudes;
    @FXML private Label lblSolSubtitulo;
    @FXML private Label lblSolTotal;
    @FXML private Label lblSolPendientes;
    @FXML private Label lblSolAprobadas;
    @FXML private ComboBox<Object> cbSolFiltroEstado;
    @FXML private TableView<Solicitud> tblSolicitudes;
    @FXML private TableColumn<Solicitud, String> colSolId;
    @FXML private TableColumn<Solicitud, String> colSolEspacio;
    @FXML private TableColumn<Solicitud, String> colSolDocente;
    @FXML private TableColumn<Solicitud, String> colSolMateria;
    @FXML private TableColumn<Solicitud, String> colSolGrupo;
    @FXML private TableColumn<Solicitud, String> colSolAlumnos;
    @FXML private TableColumn<Solicitud, String> colSolFecha;
    @FXML private TableColumn<Solicitud, String> colSolHorario;
    @FXML private TableColumn<Solicitud, String> colSolEstado;
    @FXML private TableColumn<Solicitud, String> colSolMotivo;
    @FXML private HBox boxSolAcciones;
    @FXML private Button btnSolAprobar;
    @FXML private Button btnSolRechazar;

    // --- Registro de uso ---
    @FXML private VBox viewUso;
    @FXML private DatePicker dpUsoDia;
    @FXML private TableView<Solicitud> tblUso;
    @FXML private TableColumn<Solicitud, String> colUsoId;
    @FXML private TableColumn<Solicitud, String> colUsoEspacio;
    @FXML private TableColumn<Solicitud, String> colUsoDocente;
    @FXML private TableColumn<Solicitud, String> colUsoMateria;
    @FXML private TableColumn<Solicitud, String> colUsoHorario;
    @FXML private TableColumn<Solicitud, String> colUsoEntrada;
    @FXML private TableColumn<Solicitud, String> colUsoSalida;
    @FXML private TableColumn<Solicitud, String> colUsoEstado;
    @FXML private TableColumn<Solicitud, String> colUsoObs;
    @FXML private Button btnUsoEntrada;
    @FXML private Button btnUsoSalida;
    @FXML private Button btnUsoNoSePresento;

    // --- Docentes ---
    @FXML private VBox viewDocentes;
    @FXML private TableView<Docente> tblDocentes;
    @FXML private TableColumn<Docente, String> colDocNum;
    @FXML private TableColumn<Docente, String> colDocNombre;
    @FXML private TableColumn<Docente, String> colDocCorreo;
    @FXML private TextField tfDocNum;
    @FXML private TextField tfDocNombre;
    @FXML private TextField tfDocCorreo;
    @FXML private Button btnDocAgregar;

    // --- Espacios y bloqueos ---
    @FXML private VBox viewEspacios;
    @FXML private TableView<Espacio> tblEspacios;
    @FXML private TableColumn<Espacio, String> colEspId;
    @FXML private TableColumn<Espacio, String> colEspNombre;
    @FXML private TableColumn<Espacio, String> colEspTipo;
    @FXML private TableColumn<Espacio, String> colEspEdificio;
    @FXML private TableColumn<Espacio, String> colEspCapacidad;
    @FXML private TableColumn<Espacio, String> colEspEquipo;
    @FXML private TableColumn<Espacio, String> colEspActivo;
    @FXML private Button btnEspActivar;
    @FXML private TextField tfEspId;
    @FXML private TextField tfEspNombre;
    @FXML private ComboBox<TipoEspacio> cbEspTipo;
    @FXML private ComboBox<String> cbEspEdificio;
    @FXML private TextField tfEspCapacidad;
    @FXML private TextField tfEspResponsable;
    @FXML private TextField tfEspEquipo;
    @FXML private Button btnEspAgregar;
    @FXML private ComboBox<String> cbBloqEdificio;
    @FXML private ComboBox<Espacio> cbBloqEspacio;
    @FXML private DatePicker dpBloqFecha;
    @FXML private TextField tfBloqMotivo;
    @FXML private ComboBox<LocalTime> cbBloqInicio;
    @FXML private ComboBox<LocalTime> cbBloqFin;
    @FXML private Button btnBloqAgregar;

    // --- Reportes ---
    @FXML private VBox viewReportes;
    @FXML private DatePicker dpRepDesde;
    @FXML private DatePicker dpRepHasta;
    @FXML private TextField tfRepNombre;
    @FXML private Button btnRepGenerar;
    @FXML private TextArea taRepSalida;

    public StackPane getRootStack() { return rootStack; }
    public StackPane getPaneInicio() { return paneInicio; }
    public ImageView getImgLogoInicio() { return imgLogoInicio; }
    public Button getBtnInicioIngresar() { return btnInicioIngresar; }
    public Button getBtnInicioAyuda() { return btnInicioAyuda; }
    public Button getBtnInicioSalir() { return btnInicioSalir; }
    public Label getLblSugerencia() { return lblSugerencia; }

    public StackPane getPaneLogin() { return paneLogin; }
    public ToggleButton getTbRolJefe() { return tbRolJefe; }
    public ToggleButton getTbRolAuxiliar() { return tbRolAuxiliar; }
    public Button getBtnLoginEntrar() { return btnLoginEntrar; }
    public Button getBtnLoginVolver() { return btnLoginVolver; }

    public BorderPane getPanePrincipal() { return panePrincipal; }
    public ToggleButton getBtnNavCalendario() { return btnNavCalendario; }
    public ToggleButton getBtnNavSolicitar() { return btnNavSolicitar; }
    public ToggleButton getBtnNavSolicitudes() { return btnNavSolicitudes; }
    public ToggleButton getBtnNavUso() { return btnNavUso; }
    public ToggleButton getBtnNavDocentes() { return btnNavDocentes; }
    public ToggleButton getBtnNavEspacios() { return btnNavEspacios; }
    public ToggleButton getBtnNavReportes() { return btnNavReportes; }
    public Label getLblUsuarioNombre() { return lblUsuarioNombre; }
    public Label getLblUsuarioRol() { return lblUsuarioRol; }
    public Button getBtnCambiarRol() { return btnCambiarRol; }

    public VBox getViewCalendario() { return viewCalendario; }
    public ComboBox<String> getCbCalEdificio() { return cbCalEdificio; }
    public ComboBox<Espacio> getCbCalEspacio() { return cbCalEspacio; }
    public DatePicker getDpCalFecha() { return dpCalFecha; }
    public Button getBtnCalAnterior() { return btnCalAnterior; }
    public Button getBtnCalHoy() { return btnCalHoy; }
    public Button getBtnCalSiguiente() { return btnCalSiguiente; }
    public Label getLblCalSemana() { return lblCalSemana; }
    public GridPane getGridCalendario() { return gridCalendario; }

    public VBox getViewSolicitar() { return viewSolicitar; }
    public ComboBox<Docente> getCbSolDocente() { return cbSolDocente; }
    public Label getLblSolInfoDocente() { return lblSolInfoDocente; }
    public ComboBox<String> getCbSolEdificio() { return cbSolEdificio; }
    public ComboBox<Espacio> getCbSolEspacio() { return cbSolEspacio; }
    public Label getLblSolInfoEspacio() { return lblSolInfoEspacio; }
    public DatePicker getDpSolFecha() { return dpSolFecha; }
    public ComboBox<LocalTime> getCbSolInicio() { return cbSolInicio; }
    public ComboBox<LocalTime> getCbSolFin() { return cbSolFin; }
    public Spinner<Integer> getSpSolAlumnos() { return spSolAlumnos; }
    public TextField getTfSolMateria() { return tfSolMateria; }
    public TextField getTfSolGrupo() { return tfSolGrupo; }
    public TextArea getTaSolReq() { return taSolReq; }
    public Button getBtnSolVerificar() { return btnSolVerificar; }
    public Button getBtnSolEnviar() { return btnSolEnviar; }
    public Label getLblSolResultado() { return lblSolResultado; }

    public VBox getViewSolicitudes() { return viewSolicitudes; }
    public Label getLblSolSubtitulo() { return lblSolSubtitulo; }
    public Label getLblSolTotal() { return lblSolTotal; }
    public Label getLblSolPendientes() { return lblSolPendientes; }
    public Label getLblSolAprobadas() { return lblSolAprobadas; }
    public ComboBox<Object> getCbSolFiltroEstado() { return cbSolFiltroEstado; }
    public TableView<Solicitud> getTblSolicitudes() { return tblSolicitudes; }
    public TableColumn<Solicitud, String> getColSolId() { return colSolId; }
    public TableColumn<Solicitud, String> getColSolEspacio() { return colSolEspacio; }
    public TableColumn<Solicitud, String> getColSolDocente() { return colSolDocente; }
    public TableColumn<Solicitud, String> getColSolMateria() { return colSolMateria; }
    public TableColumn<Solicitud, String> getColSolGrupo() { return colSolGrupo; }
    public TableColumn<Solicitud, String> getColSolAlumnos() { return colSolAlumnos; }
    public TableColumn<Solicitud, String> getColSolFecha() { return colSolFecha; }
    public TableColumn<Solicitud, String> getColSolHorario() { return colSolHorario; }
    public TableColumn<Solicitud, String> getColSolEstado() { return colSolEstado; }
    public TableColumn<Solicitud, String> getColSolMotivo() { return colSolMotivo; }
    public HBox getBoxSolAcciones() { return boxSolAcciones; }
    public Button getBtnSolAprobar() { return btnSolAprobar; }
    public Button getBtnSolRechazar() { return btnSolRechazar; }

    public VBox getViewUso() { return viewUso; }
    public DatePicker getDpUsoDia() { return dpUsoDia; }
    public TableView<Solicitud> getTblUso() { return tblUso; }
    public TableColumn<Solicitud, String> getColUsoId() { return colUsoId; }
    public TableColumn<Solicitud, String> getColUsoEspacio() { return colUsoEspacio; }
    public TableColumn<Solicitud, String> getColUsoDocente() { return colUsoDocente; }
    public TableColumn<Solicitud, String> getColUsoMateria() { return colUsoMateria; }
    public TableColumn<Solicitud, String> getColUsoHorario() { return colUsoHorario; }
    public TableColumn<Solicitud, String> getColUsoEntrada() { return colUsoEntrada; }
    public TableColumn<Solicitud, String> getColUsoSalida() { return colUsoSalida; }
    public TableColumn<Solicitud, String> getColUsoEstado() { return colUsoEstado; }
    public TableColumn<Solicitud, String> getColUsoObs() { return colUsoObs; }
    public Button getBtnUsoEntrada() { return btnUsoEntrada; }
    public Button getBtnUsoSalida() { return btnUsoSalida; }
    public Button getBtnUsoNoSePresento() { return btnUsoNoSePresento; }

    public VBox getViewDocentes() { return viewDocentes; }
    public TableView<Docente> getTblDocentes() { return tblDocentes; }
    public TableColumn<Docente, String> getColDocNum() { return colDocNum; }
    public TableColumn<Docente, String> getColDocNombre() { return colDocNombre; }
    public TableColumn<Docente, String> getColDocCorreo() { return colDocCorreo; }
    public TextField getTfDocNum() { return tfDocNum; }
    public TextField getTfDocNombre() { return tfDocNombre; }
    public TextField getTfDocCorreo() { return tfDocCorreo; }
    public Button getBtnDocAgregar() { return btnDocAgregar; }

    public VBox getViewEspacios() { return viewEspacios; }
    public TableView<Espacio> getTblEspacios() { return tblEspacios; }
    public TableColumn<Espacio, String> getColEspId() { return colEspId; }
    public TableColumn<Espacio, String> getColEspNombre() { return colEspNombre; }
    public TableColumn<Espacio, String> getColEspTipo() { return colEspTipo; }
    public TableColumn<Espacio, String> getColEspEdificio() { return colEspEdificio; }
    public TableColumn<Espacio, String> getColEspCapacidad() { return colEspCapacidad; }
    public TableColumn<Espacio, String> getColEspEquipo() { return colEspEquipo; }
    public TableColumn<Espacio, String> getColEspActivo() { return colEspActivo; }
    public Button getBtnEspActivar() { return btnEspActivar; }
    public TextField getTfEspId() { return tfEspId; }
    public TextField getTfEspNombre() { return tfEspNombre; }
    public ComboBox<TipoEspacio> getCbEspTipo() { return cbEspTipo; }
    public ComboBox<String> getCbEspEdificio() { return cbEspEdificio; }
    public TextField getTfEspCapacidad() { return tfEspCapacidad; }
    public TextField getTfEspResponsable() { return tfEspResponsable; }
    public TextField getTfEspEquipo() { return tfEspEquipo; }
    public Button getBtnEspAgregar() { return btnEspAgregar; }
    public ComboBox<String> getCbBloqEdificio() { return cbBloqEdificio; }
    public ComboBox<Espacio> getCbBloqEspacio() { return cbBloqEspacio; }
    public DatePicker getDpBloqFecha() { return dpBloqFecha; }
    public TextField getTfBloqMotivo() { return tfBloqMotivo; }
    public ComboBox<LocalTime> getCbBloqInicio() { return cbBloqInicio; }
    public ComboBox<LocalTime> getCbBloqFin() { return cbBloqFin; }
    public Button getBtnBloqAgregar() { return btnBloqAgregar; }

    public VBox getViewReportes() { return viewReportes; }
    public DatePicker getDpRepDesde() { return dpRepDesde; }
    public DatePicker getDpRepHasta() { return dpRepHasta; }
    public TextField getTfRepNombre() { return tfRepNombre; }
    public Button getBtnRepGenerar() { return btnRepGenerar; }
    public TextArea getTaRepSalida() { return taRepSalida; }
}
