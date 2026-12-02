package mx.edu.labs.db;

import java.io.File;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gestión de la conexión a la base de datos Microsoft Access (.accdb)
 * utilizando la biblioteca UCanAccess.
 */
public final class ConexionBD {
    private static final String NOMBRE_BD = "ApartadosLabs.accdb";
    private static String rutaPersonalizada = null;
    private static Connection conexion = null;

    static {
        try {
            Class.forName("net.ucanaccess.jdbc.UcanaccessDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("Advertencia: Driver de UCanAccess no encontrado en el classpath: " + e.getMessage());
        }
    }

    private ConexionBD() { }

    /** Permite establecer una ruta personalizada al archivo .accdb si se requiere. */
    public static void setRutaPersonalizada(String ruta) {
        if (conexion != null) {
            cerrar();
        }
        rutaPersonalizada = ruta;
    }

    /** Obtiene la ruta física del archivo .accdb buscando en el directorio de trabajo y en carpetas conocidas del proyecto. */
    public static String getRutaBD() {
        if (rutaPersonalizada != null && !rutaPersonalizada.isBlank()) {
            return new File(rutaPersonalizada).getAbsolutePath();
        }
        File actual = new File(NOMBRE_BD);
        if (actual.exists()) {
            return actual.getAbsolutePath();
        }
        String userHome = System.getProperty("user.home");
        File enOneDrive = new File(userHome, "OneDrive/Escritorio/prototipo-labs/" + NOMBRE_BD);
        if (enOneDrive.exists()) {
            return enOneDrive.getAbsolutePath();
        }
        File enEscritorio = new File(userHome, "Escritorio/prototipo-labs/" + NOMBRE_BD);
        if (enEscritorio.exists()) {
            return enEscritorio.getAbsolutePath();
        }
        File enDesktop = new File(userHome, "Desktop/prototipo-labs/" + NOMBRE_BD);
        if (enDesktop.exists()) {
            return enDesktop.getAbsolutePath();
        }
        return actual.getAbsolutePath();
    }

    /**
     * Retorna una conexión activa a la base de datos Access.
     * Si el archivo .accdb no existe, UCanAccess lo creará automáticamente con newDatabaseVersion=V2010.
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (conexion != null && !conexion.isClosed()) {
            return conexion;
        }

        String ruta = getRutaBD();
        String url = "jdbc:ucanaccess://" + ruta + ";newDatabaseVersion=V2010;memory=true";
        conexion = DriverManager.getConnection(url);
        return conexion;
    }

    /**
     * Verifica la existencia de las tablas del sistema y las crea automáticamente si aún no existen.
     */
    public static synchronized void inicializarTablas() {
        try (Connection con = getConnection();
             Statement st = con.createStatement()) {

            DatabaseMetaData meta = con.getMetaData();

            if (!existeTabla(meta, "Docentes")) {
                st.executeUpdate("CREATE TABLE Docentes (" +
                        "numEmpleado VARCHAR(20) PRIMARY KEY, " +
                        "nombre VARCHAR(100) NOT NULL, " +
                        "correo VARCHAR(100))");
                System.out.println("[BD] Tabla 'Docentes' creada exitosamente.");
            }

            if (!existeTabla(meta, "Espacios")) {
                st.executeUpdate("CREATE TABLE Espacios (" +
                        "id VARCHAR(20) PRIMARY KEY, " +
                        "nombre VARCHAR(100) NOT NULL, " +
                        "tipo VARCHAR(30) NOT NULL, " +
                        "ubicacion VARCHAR(100) NOT NULL, " +
                        "capacidad INT NOT NULL, " +
                        "equipamiento VARCHAR(255), " +
                        "responsable VARCHAR(100), " +
                        "activo YESNO NOT NULL)");
                System.out.println("[BD] Tabla 'Espacios' creada exitosamente.");
            }

            if (!existeTabla(meta, "Solicitudes")) {
                st.executeUpdate("CREATE TABLE Solicitudes (" +
                        "id INT PRIMARY KEY, " +
                        "idEspacio VARCHAR(20) NOT NULL, " +
                        "numEmpleadoDocente VARCHAR(20) NOT NULL, " +
                        "materia VARCHAR(100) NOT NULL, " +
                        "grupo VARCHAR(20) NOT NULL, " +
                        "alumnos INT NOT NULL, " +
                        "[fecha] DATE NOT NULL, " +
                        "horaInicio VARCHAR(8) NOT NULL, " +
                        "horaFin VARCHAR(8) NOT NULL, " +
                        "requerimientos VARCHAR(255), " +
                        "creadaEn TIMESTAMP, " +
                        "estado VARCHAR(30) NOT NULL, " +
                        "motivoRechazo VARCHAR(255), " +
                        "CONSTRAINT fk_sol_esp FOREIGN KEY (idEspacio) REFERENCES Espacios(id), " +
                        "CONSTRAINT fk_sol_doc FOREIGN KEY (numEmpleadoDocente) REFERENCES Docentes(numEmpleado))");
                System.out.println("[BD] Tabla 'Solicitudes' creada exitosamente.");
            }

            if (!existeTabla(meta, "Bloqueos")) {
                st.executeUpdate("CREATE TABLE Bloqueos (" +
                        "id INT PRIMARY KEY, " +
                        "idEspacio VARCHAR(20) NOT NULL, " +
                        "[fecha] DATE NOT NULL, " +
                        "horaInicio VARCHAR(8) NOT NULL, " +
                        "horaFin VARCHAR(8) NOT NULL, " +
                        "motivo VARCHAR(255) NOT NULL, " +
                        "CONSTRAINT fk_bloq_esp FOREIGN KEY (idEspacio) REFERENCES Espacios(id))");
                System.out.println("[BD] Tabla 'Bloqueos' creada exitosamente.");
            }

            if (!existeTabla(meta, "RegistrosUso")) {
                st.executeUpdate("CREATE TABLE RegistrosUso (" +
                        "idSolicitud INT PRIMARY KEY, " +
                        "horaEntrada VARCHAR(8), " +
                        "horaSalida VARCHAR(8), " +
                        "observaciones VARCHAR(255), " +
                        "CONSTRAINT fk_reg_sol FOREIGN KEY (idSolicitud) REFERENCES Solicitudes(id))");
                System.out.println("[BD] Tabla 'RegistrosUso' creada exitosamente.");
            }

        } catch (SQLException e) {
            System.err.println("Error al inicializar las tablas de la base de datos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static boolean existeTabla(DatabaseMetaData meta, String nombreTabla) throws SQLException {
        try (ResultSet rs = meta.getTables(null, null, null, new String[]{"TABLE"})) {
            while (rs.next()) {
                String tableName = rs.getString("TABLE_NAME");
                if (tableName != null && tableName.equalsIgnoreCase(nombreTabla)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Cierra la conexión si está abierta. */
    public static synchronized void cerrar() {
        if (conexion != null) {
            try {
                if (!conexion.isClosed()) {
                    conexion.close();
                }
            } catch (SQLException ignored) {
            } finally {
                conexion = null;
            }
        }
    }

    /** Comprueba si la base de datos responde correctamente. */
    public static boolean probarConexion() {
        try (Connection con = getConnection()) {
            return con != null && !con.isClosed();
        } catch (SQLException e) {
            System.err.println("Prueba de conexión falló: " + e.getMessage());
            return false;
        }
    }
}
